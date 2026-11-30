import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  DeskBookingService,
  WorkplaceDesk,
  DeskReservationHistory,
  MeetingRoom,
  ReserveDeskRequest,
  ReserveRoomRequest
} from '../../../core/services/desk-booking.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-desk-booking',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './desk-booking.html',
  styleUrls: ['./desk-booking.scss']
})
export class DeskBookingComponent implements OnInit {
  private deskService = inject(DeskBookingService);
  private tokenStorage = inject(TokenStorageService);
  private toastService = inject(ToastService);

  activeTab: 'desks' | 'rooms' | 'my-bookings' = 'desks';

  branches = [
    { id: 1, name: 'Bangalore Tech Park (HQ)', city: 'Bangalore' },
    { id: 2, name: 'Mumbai BKC Financial Hub', city: 'Mumbai' },
    { id: 3, name: 'Delaware Innovation Hub', city: 'Delaware' },
    { id: 4, name: 'Singapore Regional Hub', city: 'Singapore' }
  ];

  selectedBranchId = 1;
  selectedFloor: number | null = null;
  selectedDate: string = new Date().toISOString().split('T')[0];
  selectedDeskTypeFilter = 'ALL';

  desks: WorkplaceDesk[] = [];
  meetingRooms: MeetingRoom[] = [];
  myReservations: DeskReservationHistory[] = [];

  loadingDesks = false;
  loadingRooms = false;
  loadingMyBookings = false;
  actionLoading = false;
  successMessage = '';
  errorMessage = '';

  // Desk Booking Modal
  showDeskModal = false;
  selectedDesk: WorkplaceDesk | null = null;
  deskBookingSlot: 'FULL_DAY' | 'MORNING' | 'AFTERNOON' = 'FULL_DAY';

  // Room Booking Modal
  showRoomModal = false;
  selectedRoom: MeetingRoom | null = null;
  roomBookingForm = {
    date: new Date().toISOString().split('T')[0],
    startTime: '10:00:00',
    endTime: '11:00:00',
    meetingTitle: '',
    attendeeCount: 4
  };

  ngOnInit(): void {
    this.loadDesks();
    this.loadRooms();
    this.loadMyReservations();
  }

  onFilterChange(): void {
    this.loadDesks();
    this.loadRooms();
  }

  loadDesks(): void {
    this.loadingDesks = true;
    this.deskService.getDesks(this.selectedBranchId, this.selectedFloor || undefined, this.selectedDate)
      .subscribe({
        next: (res) => {
          this.loadingDesks = false;
          this.desks = res.data || [];
        },
        error: (err) => {
          this.loadingDesks = false;
          console.error(err);
        }
      });
  }

  loadRooms(): void {
    this.loadingRooms = true;
    this.deskService.getRooms(this.selectedBranchId, this.selectedDate).subscribe({
      next: (res) => {
        this.loadingRooms = false;
        this.meetingRooms = res.data || [];
      },
      error: (err) => {
        this.loadingRooms = false;
        console.error(err);
      }
    });
  }

  loadMyReservations(): void {
    this.loadingMyBookings = true;
    this.deskService.getMyReservations().subscribe({
      next: (res) => {
        this.loadingMyBookings = false;
        this.myReservations = res.data || [];
      },
      error: () => {
        this.loadingMyBookings = false;
      }
    });
  }

  get filteredDesks(): WorkplaceDesk[] {
    if (this.selectedDeskTypeFilter === 'ALL') {
      return this.desks;
    }
    return this.desks.filter(d => d.deskType === this.selectedDeskTypeFilter);
  }

  openDeskBooking(desk: WorkplaceDesk): void {
    if (desk.isReserved) return;
    this.selectedDesk = desk;
    this.deskBookingSlot = 'FULL_DAY';
    this.showDeskModal = true;
  }

  closeDeskBooking(): void {
    this.showDeskModal = false;
    this.selectedDesk = null;
  }

  confirmDeskBooking(): void {
    if (!this.selectedDesk) return;

    this.actionLoading = true;
    const req: ReserveDeskRequest = {
      deskId: this.selectedDesk.id,
      date: this.selectedDate,
      slot: this.deskBookingSlot
    };

    this.deskService.reserveDesk(req).subscribe({
      next: (res) => {
        this.actionLoading = false;
        this.showDeskModal = false;
        this.successMessage = `🎉 Desk ${this.selectedDesk?.deskCode} booked successfully for ${this.selectedDate} (${this.deskBookingSlot})!`;
        this.loadDesks();
        this.loadMyReservations();
        setTimeout(() => this.successMessage = '', 6000);
      },
      error: (err) => {
        this.actionLoading = false;
        this.errorMessage = err.error?.message || 'Failed to reserve desk. It may have just been booked by another colleague.';
        setTimeout(() => this.errorMessage = '', 6000);
      }
    });
  }

  cancelDeskReservation(resId: number): void {
    if (!confirm('Are you sure you want to cancel this desk reservation?')) return;

    this.actionLoading = true;
    this.deskService.cancelReservation(resId).subscribe({
      next: () => {
        this.actionLoading = false;
        this.successMessage = 'Reservation cancelled successfully';
        this.loadDesks();
        this.loadMyReservations();
        setTimeout(() => this.successMessage = '', 5000);
      },
      error: (err) => {
        this.actionLoading = false;
        this.errorMessage = err.error?.message || 'Failed to cancel reservation';
      }
    });
  }

  openRoomBooking(room: MeetingRoom): void {
    this.selectedRoom = room;
    this.roomBookingForm = {
      date: this.selectedDate,
      startTime: '10:00:00',
      endTime: '11:00:00',
      meetingTitle: '',
      attendeeCount: 4
    };
    this.showRoomModal = true;
  }

  closeRoomBooking(): void {
    this.showRoomModal = false;
    this.selectedRoom = null;
  }

  confirmRoomBooking(): void {
    if (!this.selectedRoom) return;
    if (!this.roomBookingForm.meetingTitle || this.roomBookingForm.meetingTitle.trim().length < 3) {
      this.toastService.warning('Please enter a descriptive meeting title (at least 3 characters)', 'Booking Form');
      return;
    }

    this.actionLoading = true;
    const req: ReserveRoomRequest = {
      roomId: this.selectedRoom.id,
      date: this.roomBookingForm.date,
      startTime: this.roomBookingForm.startTime,
      endTime: this.roomBookingForm.endTime,
      meetingTitle: this.roomBookingForm.meetingTitle,
      attendeeCount: this.roomBookingForm.attendeeCount
    };

    this.deskService.reserveRoom(req).subscribe({
      next: () => {
        this.actionLoading = false;
        this.showRoomModal = false;
        this.successMessage = `🎉 Meeting Room "${this.selectedRoom?.roomName}" booked successfully!`;
        this.loadRooms();
        setTimeout(() => this.successMessage = '', 6000);
      },
      error: (err) => {
        this.actionLoading = false;
        this.errorMessage = err.error?.message || 'Failed to book room. Time slot may overlap with an existing session.';
        setTimeout(() => this.errorMessage = '', 6000);
      }
    });
  }

  getDeskTypeIcon(type: string): string {
    switch (type) {
      case 'STANDING_DESK': return 'fas fa-arrows-alt-v text-info';
      case 'DUAL_MONITOR': return 'fas fa-desktop text-primary';
      case 'POD_DESK': return 'fas fa-cube text-warning';
      default: return 'fas fa-laptop text-secondary';
    }
  }

  parseFeatures(features: string): string[] {
    if (!features) return [];
    return features.split(',').map(f => f.trim());
  }
}
