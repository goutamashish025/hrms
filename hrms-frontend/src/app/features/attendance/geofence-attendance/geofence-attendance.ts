import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { GeofenceService, OfficeBranchItem, PunchRecordItem } from '../../../core/services/geofence.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-geofence-attendance',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './geofence-attendance.html',
  styleUrls: ['./geofence-attendance.scss']
})
export class GeofenceAttendanceComponent implements OnInit {
  private geofenceService = inject(GeofenceService);
  private tokenStorage = inject(TokenStorageService);

  branches: OfficeBranchItem[] = [];
  selectedBranchId: number = 1;
  userLat: number = 12.9716; // Defaults to Bengaluru HQ
  userLng: number = 77.5946;
  isLocating: boolean = false;
  punching: boolean = false;

  userRole: string = '';
  isHrOrAdmin: boolean = false;
  activeView: 'my' | 'company' = 'my';

  myPunches: PunchRecordItem[] = [];
  companyPunches: PunchRecordItem[] = [];

  successMessage: string = '';
  errorMessage: string = '';

  // Stats computed
  todayWorkHours: number = 0;
  todayOvertime: number = 0;
  todayCompOff: number = 0;

  ngOnInit(): void {
    let r = this.tokenStorage.getItem('role') || '';
    if (!r) {
      const rawUser = this.tokenStorage.getItem('user');
      if (rawUser) {
        try {
          r = JSON.parse(rawUser).role || '';
        } catch (e) {}
      }
    }
    this.userRole = (r || '').replace('ROLE_', '').toUpperCase().trim();
    this.isHrOrAdmin = this.userRole === 'HR_MANAGER' || this.userRole === 'ADMIN';

    this.detectLocation();
    this.loadBranches();
    this.loadMyPunches();
    if (this.isHrOrAdmin) {
      this.loadCompanyPunches();
    }
  }

  detectLocation(): void {
    if (navigator.geolocation) {
      this.isLocating = true;
      navigator.geolocation.getCurrentPosition(
        (pos) => {
          this.userLat = Number(pos.coords.latitude.toFixed(6));
          this.userLng = Number(pos.coords.longitude.toFixed(6));
          this.isLocating = false;
        },
        (err) => {
          console.warn('Geolocation blocked or unavailable, using branch default coordinates', err);
          this.isLocating = false;
        },
        { enableHighAccuracy: true, timeout: 5000 }
      );
    }
  }

  loadBranches(): void {
    this.geofenceService.getBranches().subscribe({
      next: (res) => {
        if (res?.data) {
          this.branches = res.data;
          if (this.branches.length > 0 && !this.selectedBranchId) {
            this.selectedBranchId = this.branches[0].id;
          }
        }
      },
      error: (err) => console.error('Failed to load branches', err)
    });
  }

  loadMyPunches(): void {
    this.geofenceService.getMyPunches().subscribe({
      next: (res) => {
        if (res?.data) {
          this.myPunches = res.data;
          this.computeStats(this.myPunches);
        }
      },
      error: (err) => console.error('Failed to load my punches', err)
    });
  }

  loadCompanyPunches(): void {
    this.geofenceService.getAllPunches().subscribe({
      next: (res) => {
        if (res?.data) {
          this.companyPunches = res.data;
        }
      },
      error: (err) => console.error('Failed to load company punches', err)
    });
  }

  computeStats(punches: PunchRecordItem[]): void {
    if (punches.length > 0) {
      const latest = punches[0];
      this.todayWorkHours = latest.workHoursToday || 0;
      this.todayOvertime = latest.overtimeHours || 0;
      this.todayCompOff = latest.compOffEarned || 0;
    }
  }

  get selectedBranch(): OfficeBranchItem | undefined {
    return this.branches.find(b => b.id === Number(this.selectedBranchId));
  }

  getPunchDistance(): number {
    const branch = this.selectedBranch;
    if (!branch) return 0;
    // Haversine calculation preview
    const R = 6371000;
    const dLat = (this.userLat - branch.latitude) * Math.PI / 180;
    const dLon = (this.userLng - branch.longitude) * Math.PI / 180;
    const a =
      Math.sin(dLat / 2) * Math.sin(dLat / 2) +
      Math.cos(branch.latitude * Math.PI / 180) * Math.cos(this.userLat * Math.PI / 180) *
      Math.sin(dLon / 2) * Math.sin(dLon / 2);
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    return Math.round(R * c);
  }

  isWithinRadius(): boolean {
    const branch = this.selectedBranch;
    if (!branch) return true;
    return this.getPunchDistance() <= branch.radiusMeters;
  }

  snapToBranchCoordinates(): void {
    const branch = this.selectedBranch;
    if (branch) {
      this.userLat = branch.latitude;
      this.userLng = branch.longitude;
      this.successMessage = `GPS simulated to inside ${branch.branchName} (${branch.city}) geofence perimeter.`;
      setTimeout(() => this.successMessage = '', 4000);
    }
  }

  punch(type: 'CHECK_IN' | 'CHECK_OUT'): void {
    this.punching = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.geofenceService.punch({
      branchId: Number(this.selectedBranchId),
      userLatitude: this.userLat,
      userLongitude: this.userLng,
      punchType: type
    }).subscribe({
      next: (res) => {
        this.punching = false;
        if (res?.data) {
          const rec: PunchRecordItem = res.data;
          this.successMessage = `${type === 'CHECK_IN' ? 'Check-In' : 'Check-Out'} successful! Distance: ${rec.distanceMeters}m (${rec.withinGeofence ? 'Inside Geofence' : 'Outside Perimeter Alert'}). Today: ${rec.workHoursToday}h, Overtime: ${rec.overtimeHours}h.`;
          this.loadMyPunches();
          if (this.isHrOrAdmin) {
            this.loadCompanyPunches();
          }
        }
      },
      error: (err) => {
        this.punching = false;
        this.errorMessage = err?.error?.message || 'Check-in failed. Please verify your GPS signal.';
      }
    });
  }
}
