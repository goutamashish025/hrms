import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  HelpdeskService,
  TicketSummary,
  TicketDetail,
  HelpdeskStats,
  CreateTicketRequest,
  UpdateTicketStatusRequest,
  AddCommentRequest
} from '../../../core/services/helpdesk.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-helpdesk-tickets',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './helpdesk-tickets.html',
  styleUrls: ['./helpdesk-tickets.scss']
})
export class HelpdeskTicketsComponent implements OnInit {
  private helpdeskService = inject(HelpdeskService);
  private tokenStorage = inject(TokenStorageService);

  userRole = '';
  isHrOrAdmin = false;

  activeTab: 'all' | 'my' = 'my';

  stats: HelpdeskStats | null = null;
  tickets: TicketSummary[] = [];
  loading = false;
  successMessage = '';
  errorMessage = '';

  // Filter
  categoryFilter = 'ALL';
  statusFilter = 'ALL';
  priorityFilter = 'ALL';
  searchTerm = '';

  // Create Ticket Modal
  showCreateModal = false;
  newTicket: CreateTicketRequest = {
    title: '',
    category: 'IT_HARDWARE',
    priority: 'MEDIUM',
    description: ''
  };

  // Ticket Details & Thread Modal
  showDetailModal = false;
  activeTicket: TicketDetail | null = null;
  newCommentText = '';
  isInternalNote = false;
  submittingComment = false;

  // HR Status Update in Modal
  updateStatusVal = '';
  resolutionNotesVal = '';

  categories = [
    { value: 'IT_HARDWARE', label: 'IT Hardware & Workstations' },
    { value: 'SOFTWARE_ACCESS', label: 'Software Access & VPN / Cloud' },
    { value: 'PAYROLL_ISSUE', label: 'Payroll & Tax Discrepancy' },
    { value: 'HR_QUERY', label: 'HR Policy & Benefits' },
    { value: 'GENERAL', label: 'General Administrative Query' }
  ];

  priorities = ['LOW', 'MEDIUM', 'HIGH', 'URGENT'];

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN'].includes(this.userRole.toUpperCase());

    if (this.isHrOrAdmin) {
      this.activeTab = 'all';
      this.loadAllTickets();
    } else {
      this.activeTab = 'my';
      this.loadMyTickets();
    }
    this.loadStats();
  }

  loadStats(): void {
    this.helpdeskService.getStats().subscribe({
      next: (res) => { if (res.data) this.stats = res.data; },
      error: (err) => console.error(err)
    });
  }

  loadAllTickets(): void {
    this.loading = true;
    this.helpdeskService.getAllTickets(this.categoryFilter, this.statusFilter, this.priorityFilter).subscribe({
      next: (res) => {
        this.loading = false;
        this.tickets = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadMyTickets(): void {
    this.loading = true;
    this.helpdeskService.getMyTickets().subscribe({
      next: (res) => {
        this.loading = false;
        this.tickets = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  get filteredTickets(): TicketSummary[] {
    let list = this.tickets;
    if (this.searchTerm.trim()) {
      const q = this.searchTerm.toLowerCase();
      list = list.filter(t =>
        t.ticketNumber.toLowerCase().includes(q) ||
        t.title.toLowerCase().includes(q) ||
        t.requesterName.toLowerCase().includes(q) ||
        t.category.toLowerCase().includes(q)
      );
    }
    return list;
  }

  submitCreateTicket(): void {
    if (!this.newTicket.title.trim() || !this.newTicket.description.trim()) return;

    this.helpdeskService.createTicket(this.newTicket).subscribe({
      next: (res) => {
        this.showCreateModal = false;
        this.setFeedback(`Ticket ${res.data?.ticketNumber} created successfully.`);
        this.newTicket = { title: '', category: 'IT_HARDWARE', priority: 'MEDIUM', description: '' };
        this.loadStats();
        if (this.activeTab === 'all') this.loadAllTickets();
        else this.loadMyTickets();
      },
      error: (err) => {
        this.errorMessage = 'Failed to submit ticket.';
        console.error(err);
      }
    });
  }

  openTicketDetail(ticket: TicketSummary): void {
    this.helpdeskService.getTicketDetail(ticket.id).subscribe({
      next: (res) => {
        this.activeTicket = res.data;
        this.updateStatusVal = this.activeTicket?.status || 'OPEN';
        this.resolutionNotesVal = this.activeTicket?.resolutionNotes || '';
        this.showDetailModal = true;
      },
      error: (err) => console.error(err)
    });
  }

  submitComment(): void {
    if (!this.activeTicket || !this.newCommentText.trim()) return;

    this.submittingComment = true;
    const req: AddCommentRequest = {
      message: this.newCommentText.trim(),
      internalOnly: this.isInternalNote
    };

    this.helpdeskService.addComment(this.activeTicket.id, req).subscribe({
      next: (res) => {
        this.submittingComment = false;
        this.newCommentText = '';
        this.isInternalNote = false;
        // Refresh ticket details
        this.openTicketDetail(this.activeTicket!);
        this.loadStats();
      },
      error: (err) => {
        this.submittingComment = false;
        console.error(err);
      }
    });
  }

  submitStatusUpdate(): void {
    if (!this.activeTicket) return;

    const req: UpdateTicketStatusRequest = {
      status: this.updateStatusVal,
      resolutionNotes: this.resolutionNotesVal
    };

    this.helpdeskService.updateTicketStatus(this.activeTicket.id, req).subscribe({
      next: (res) => {
        this.activeTicket = res.data;
        this.setFeedback(`Ticket updated to ${this.updateStatusVal}`);
        this.loadStats();
        if (this.activeTab === 'all') this.loadAllTickets();
        else this.loadMyTickets();
      },
      error: (err) => {
        this.errorMessage = 'Failed to update ticket status.';
        console.error(err);
      }
    });
  }

  formatCategory(cat: string): string {
    return cat.replace(/_/g, ' ');
  }

  setFeedback(msg: string): void {
    this.successMessage = msg;
    setTimeout(() => this.successMessage = '', 4500);
  }
}
