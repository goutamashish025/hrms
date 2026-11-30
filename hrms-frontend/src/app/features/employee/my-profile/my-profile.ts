import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProfileService, Profile360 } from '../../../core/services/profile.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-my-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './my-profile.html',
  styleUrls: ['./my-profile.scss']
})
export class MyProfileComponent implements OnInit {
  private profileService = inject(ProfileService);
  private toast = inject(ToastService);

  loading = true;
  saving = false;
  activeTab: 'PERSONAL' | 'EMPLOYMENT' | 'BANKING' | 'STATUTORY' = 'PERSONAL';

  profile: Profile360 = {
    id: 0,
    employeeCode: '',
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    designation: '',
    department: '',
    role: '',
    salary: 0,
    dateOfJoining: '',
    dateOfBirth: '',
    bankAccountNumber: '',
    bankName: '',
    ifscCode: '',
    accountHolderName: '',
    panNumber: '',
    aadhaarNumber: '',
    uanNumber: '',
    pfNumber: '',
    bloodGroup: '',
    maritalStatus: '',
    emergencyContactName: '',
    emergencyContactPhone: '',
    emergencyContactRelation: '',
    currentAddress: '',
    permanentAddress: ''
  };

  editPersonalModal = false;
  editBankingModal = false;

  // Temp form models
  editForm: any = {};

  ngOnInit(): void {
    this.loadProfile();
  }

  loadProfile(): void {
    this.loading = true;
    this.profileService.getMyProfile().subscribe({
      next: (res) => {
        this.loading = false;
        if (res && res.data) {
          this.profile = res.data;
        }
      },
      error: (err) => {
        this.loading = false;
        console.error('Failed to load profile', err);
        this.toast.error('Failed to load employee profile', 'Profile Error');
      }
    });
  }

  setTab(tab: 'PERSONAL' | 'EMPLOYMENT' | 'BANKING' | 'STATUTORY'): void {
    this.activeTab = tab;
  }

  openEditPersonal(): void {
    this.editForm = {
      phone: this.profile.phone,
      bloodGroup: this.profile.bloodGroup,
      maritalStatus: this.profile.maritalStatus,
      emergencyContactName: this.profile.emergencyContactName,
      emergencyContactPhone: this.profile.emergencyContactPhone,
      emergencyContactRelation: this.profile.emergencyContactRelation,
      currentAddress: this.profile.currentAddress,
      permanentAddress: this.profile.permanentAddress
    };
    this.editPersonalModal = true;
  }

  closeEditPersonal(): void {
    this.editPersonalModal = false;
  }

  savePersonal(): void {
    this.saving = true;
    this.profileService.updateMyProfile(this.editForm).subscribe({
      next: (res) => {
        this.saving = false;
        this.editPersonalModal = false;
        if (res && res.data) {
          this.profile = res.data;
        }
        this.toast.success('Personal details and emergency contacts updated successfully!', 'Profile Updated');
      },
      error: (err) => {
        this.saving = false;
        console.error('Failed to update profile', err);
        this.toast.error('Failed to update personal details', 'Update Failed');
      }
    });
  }

  get userInitials(): string {
    const f = this.profile.firstName ? this.profile.firstName.charAt(0) : '';
    const l = this.profile.lastName ? this.profile.lastName.charAt(0) : '';
    return (f + l).toUpperCase() || 'EM';
  }
}
