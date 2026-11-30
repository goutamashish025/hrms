import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ShiftService, RosterEntry } from '../../../core/services/shift.service';

@Component({
  selector: 'app-my-schedule',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './my-schedule.html',
  styleUrls: ['./my-schedule.scss']
})
export class MyScheduleComponent implements OnInit {
  private shiftService = inject(ShiftService);

  loading = true;
  errorMessage = '';

  rosterList: RosterEntry[] = [];
  todayEntry: RosterEntry | null = null;
  upcomingEntries: RosterEntry[] = [];

  todayDateStr = '';

  ngOnInit(): void {
    const today = new Date();
    this.todayDateStr = this.formatDate(today);
    this.loadMySchedule();
  }

  formatDate(d: Date): string {
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  loadMySchedule(): void {
    this.loading = true;
    this.errorMessage = '';

    // Load 14 days before to 30 days after
    const start = new Date();
    start.setDate(start.getDate() - 7);
    const end = new Date();
    end.setDate(end.getDate() + 30);

    const startStr = this.formatDate(start);
    const endStr = this.formatDate(end);

    this.shiftService.getMyRoster(startStr, endStr).subscribe({
      next: (res) => {
        this.loading = false;
        this.rosterList = res.data || [];

        // Find today's shift
        this.todayEntry = this.rosterList.find(r => r.assignedDate === this.todayDateStr) || null;

        // Filter upcoming
        this.upcomingEntries = this.rosterList
          .filter(r => r.assignedDate >= this.todayDateStr)
          .sort((a, b) => a.assignedDate.localeCompare(b.assignedDate));
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = 'Failed to load your personal shift schedule.';
        console.error(err);
      }
    });
  }
}
