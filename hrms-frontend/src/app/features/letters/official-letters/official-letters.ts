import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { LetterService, OfficialLetterItem, GenerateLetterRequest } from '../../../core/services/letter.service';
import { EmployeeService, EmployeeItem } from '../../../core/services/employee.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-official-letters',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './official-letters.html',
  styleUrls: ['./official-letters.scss']
})
export class OfficialLettersComponent implements OnInit {
  private letterService = inject(LetterService);
  private employeeService = inject(EmployeeService);
  private tokenStorage = inject(TokenStorageService);

  userRole = '';
  isHrOrAdmin = false;
  activeTab: 'all' | 'my' = 'all';

  letters: OfficialLetterItem[] = [];
  employees: EmployeeItem[] = [];

  loading = false;
  submitting = false;
  feedbackMessage = '';
  errorMessage = '';

  // Generate Letter Modal
  showGenerateModal = false;
  newLetter: GenerateLetterRequest = {
    employeeId: 1,
    letterType: 'COMPENSATION_HIKE',
    revisedDesignation: 'Senior Technical Lead',
    revisedSalary: 75000,
    newDepartment: 'Engineering',
    effectiveDate: new Date().toISOString().substring(0, 10),
    notes: 'Merit salary revision and outstanding performance contribution.'
  };

  // Preview Modal
  selectedLetterForView: OfficialLetterItem | null = null;
  showPreviewModal = false;

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN'].includes(this.userRole.toUpperCase());
    if (!this.isHrOrAdmin) {
      this.activeTab = 'my';
    }

    this.loadLetters();
    if (this.isHrOrAdmin) {
      this.loadEmployees();
    }
  }

  setTab(tab: 'all' | 'my'): void {
    this.activeTab = tab;
    this.loadLetters();
  }

  loadLetters(): void {
    this.loading = true;
    const req$ = (this.isHrOrAdmin && this.activeTab === 'all')
      ? this.letterService.getAllLetters()
      : this.letterService.getMyLetters();

    req$.subscribe({
      next: (res) => {
        this.loading = false;
        this.letters = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadEmployees(): void {
    this.employeeService.getDirectory({ size: 100 }).subscribe({
      next: (res) => {
        this.employees = res.data?.content || [];
        if (this.employees.length > 0) {
          this.newLetter.employeeId = this.employees[0].id;
        }
      },
      error: () => {}
    });
  }

  openGenerateModal(): void {
    this.showGenerateModal = true;
  }

  submitGenerate(): void {
    this.submitting = true;
    this.letterService.generateLetter(this.newLetter).subscribe({
      next: (res) => {
        this.submitting = false;
        this.feedbackMessage = `Official Letter ${res.data?.referenceNumber} generated and archived!`;
        this.showGenerateModal = false;
        this.loadLetters();
      },
      error: () => {
        this.submitting = false;
        this.errorMessage = 'Failed to generate official letter.';
      }
    });
  }

  viewLetter(l: OfficialLetterItem): void {
    this.selectedLetterForView = l;
    this.showPreviewModal = true;
  }

  printLetter(): void {
    window.print();
  }

  getTypeBadge(type: string): string {
    switch (type) {
      case 'PROMOTION': return 'bg-success text-white';
      case 'COMPENSATION_HIKE': return 'bg-primary text-white';
      case 'TRANSFER': return 'bg-info text-dark';
      case 'EXPERIENCE': return 'bg-secondary text-white';
      default: return 'bg-dark text-white';
    }
  }
}
