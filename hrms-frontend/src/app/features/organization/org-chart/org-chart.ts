import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { OrgChartService, OrgNode, SpanOfControlMetrics, TransferManagerRequest } from '../../../core/services/org-chart.service';
import { EmployeeService, EmployeeItem } from '../../../core/services/employee.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-org-chart',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './org-chart.html',
  styleUrls: ['./org-chart.scss']
})
export class OrgChartComponent implements OnInit {
  private orgChartService = inject(OrgChartService);
  private employeeService = inject(EmployeeService);
  private tokenStorage = inject(TokenStorageService);

  userRole = '';
  isHrOrAdmin = false;

  tree: OrgNode[] = [];
  metrics: SpanOfControlMetrics | null = null;
  departments: string[] = [];
  selectedDepartment = 'ALL';
  searchTerm = '';

  loading = false;
  submitting = false;
  feedbackMessage = '';
  errorMessage = '';

  // Transfer Modal
  showTransferModal = false;
  transferForm: TransferManagerRequest = {
    employeeId: 1,
    newManagerId: 1,
    newDepartment: 'Engineering',
    effectiveDate: new Date().toISOString().substring(0, 10),
    reason: 'Strategic cross-functional re-alignment'
  };
  employeesList: EmployeeItem[] = [];
  managersList: EmployeeItem[] = [];

  // Selected Node Details
  selectedNode: OrgNode | null = null;

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN'].includes(this.userRole.toUpperCase());

    this.loadMetrics();
    this.loadTree();
    this.loadDepartments();
    this.loadEmployees();
  }

  loadMetrics(): void {
    this.orgChartService.getSpanMetrics().subscribe({
      next: (res) => {
        if (res && res.data) {
          this.metrics = res.data;
        }
      },
      error: () => {}
    });
  }

  loadTree(): void {
    this.loading = true;
    this.orgChartService.getTree(this.selectedDepartment).subscribe({
      next: (res) => {
        this.loading = false;
        this.tree = res.data || [];
        this.expandTopLevels(this.tree, 2);
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadDepartments(): void {
    this.employeeService.getDepartments().subscribe({
      next: (res) => {
        if (res && res.data) {
          this.departments = res.data;
        }
      },
      error: () => {}
    });
  }

  loadEmployees(): void {
    this.employeeService.getDirectory({ size: 200 }).subscribe({
      next: (res) => {
        this.employeesList = res.data?.content || [];
        this.managersList = this.employeesList.filter(e => e.role === 'MANAGER' || e.role === 'ADMIN' || e.role === 'HR_MANAGER');
        if (this.employeesList.length > 0) {
          this.transferForm.employeeId = this.employeesList[0].id;
        }
        if (this.managersList.length > 0) {
          this.transferForm.newManagerId = this.managersList[0].id;
        }
      },
      error: () => {}
    });
  }

  filterDepartment(dept: string): void {
    this.selectedDepartment = dept;
    this.loadTree();
  }

  toggleNode(node: OrgNode, event: MouseEvent): void {
    event.stopPropagation();
    node.expanded = !node.expanded;
  }

  selectNode(node: OrgNode): void {
    this.selectedNode = node;
  }

  openTransferModal(): void {
    this.showTransferModal = true;
  }

  submitTransfer(): void {
    this.submitting = true;
    this.orgChartService.transferReporting(this.transferForm).subscribe({
      next: (res) => {
        this.submitting = false;
        this.feedbackMessage = 'Reporting line re-routed successfully and logged in audit registry!';
        this.showTransferModal = false;
        this.loadTree();
        this.loadMetrics();
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err?.error?.message || 'Failed to re-route reporting manager.';
      }
    });
  }

  private expandTopLevels(nodes: OrgNode[], depth: number): void {
    if (depth <= 0) return;
    for (const n of nodes) {
      n.expanded = true;
      if (n.children && n.children.length > 0) {
        this.expandTopLevels(n.children, depth - 1);
      }
    }
  }
}
