import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TeamService } from '../../../core/services/team';

@Component({
  selector: 'app-team-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './team-management.html',
  styleUrls: ['./team-management.scss']
})
export class TeamManagementComponent implements OnInit {

  teams: any[] = [];
  members: any[] = [];

  selectedTeamId: number | null = null;
  selectedTeamName: string = '';

  showCreateModal = false;
  newTeam = {
    teamName: '',
    description: ''
  };
  creating = false;
  errorMessage = '';

  constructor(private teamService: TeamService) {}

  ngOnInit(): void {
    this.loadTeams();
  }

  loadTeams(): void {
    this.teamService.getTeams().subscribe({
      next: (res) => {
        this.teams = res || [];
        if (this.teams.length > 0 && !this.selectedTeamId) {
          this.selectTeam(this.teams[0]);
        }
      },
      error: (err) => console.error('Failed to load teams', err)
    });
  }

  selectTeam(team: any): void {
    this.selectedTeamId = team.id;
    this.selectedTeamName = team.teamName;

    this.teamService.getTeamMembers(team.id).subscribe({
      next: (res) => {
        this.members = res || [];
      },
      error: (err) => console.error('Failed to load team members', err)
    });
  }

  openCreateModal(): void {
    this.newTeam = { teamName: '', description: '' };
    this.errorMessage = '';
    this.showCreateModal = true;
  }

  closeCreateModal(): void {
    this.showCreateModal = false;
  }

  submitCreateTeam(): void {
    if (!this.newTeam.teamName.trim()) {
      this.errorMessage = 'Team name is required';
      return;
    }

    this.creating = true;
    this.errorMessage = '';

    this.teamService.createTeam(this.newTeam).subscribe({
      next: (created) => {
        this.creating = false;
        this.showCreateModal = false;
        this.loadTeams();
        if (created && created.id) {
          this.selectTeam(created);
        }
      },
      error: (err) => {
        this.creating = false;
        this.errorMessage = err?.error?.message || 'Failed to create team. Ensure you have HR/Admin permissions.';
      }
    });
  }
}
