import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AssetService, CompanyAsset, CreateAssetRequest, AllocateAssetRequest, ReturnAssetRequest } from '../../../core/services/asset.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';
import { EmployeeService } from '../../../core/services/employee.service';

@Component({
  selector: 'app-asset-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './asset-management.html',
  styleUrls: ['./asset-management.scss']
})
export class AssetManagementComponent implements OnInit {
  private assetService = inject(AssetService);
  private tokenStorage = inject(TokenStorageService);
  private employeeService = inject(EmployeeService);

  userRole = '';
  isHrOrAdmin = false;

  activeTab: 'inventory' | 'my' = 'my';

  myAssets: CompanyAsset[] = [];
  allAssets: CompanyAsset[] = [];
  employeesList: any[] = [];

  loading = false;
  successMessage = '';
  errorMessage = '';

  // Filters
  categoryFilter = 'ALL';
  statusFilter = 'ALL';
  searchTerm = '';

  // Modals
  showCreateModal = false;
  newAsset: CreateAssetRequest = {
    assetTag: '',
    name: '',
    category: 'LAPTOP',
    serialNumber: '',
    specifications: '',
    conditionState: 'NEW',
    notes: ''
  };

  showAllocateModal = false;
  allocateForm: AllocateAssetRequest = {
    assetId: 0,
    employeeId: 0,
    allocatedDate: new Date().toISOString().substring(0, 10),
    notes: ''
  };
  selectedAssetForAlloc: CompanyAsset | null = null;

  categories = ['LAPTOP', 'MONITOR', 'MOBILE', 'ACCESS_KEY', 'PERIPHERAL'];

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN'].includes(this.userRole.toUpperCase());

    if (this.isHrOrAdmin) {
      this.activeTab = 'inventory';
      this.loadAllAssets();
      this.loadEmployeesList();
    } else {
      this.activeTab = 'my';
    }
    this.loadMyAssets();
  }

  loadMyAssets(): void {
    this.loading = true;
    this.assetService.getMyAssets().subscribe({
      next: (res) => {
        this.loading = false;
        this.myAssets = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadAllAssets(): void {
    this.loading = true;
    this.assetService.getAllAssets(this.categoryFilter, this.statusFilter).subscribe({
      next: (res) => {
        this.loading = false;
        this.allAssets = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadEmployeesList(): void {
    this.employeeService.getDirectory({ page: 0, size: 150 }).subscribe({
      next: (res: any) => {
        if (res.data?.content) {
          this.employeesList = res.data.content;
        }
      },
      error: (err: any) => console.error(err)
    });
  }

  get filteredAssets(): CompanyAsset[] {
    let list = this.allAssets;
    if (this.searchTerm.trim()) {
      const q = this.searchTerm.toLowerCase();
      list = list.filter(a =>
        a.assetTag.toLowerCase().includes(q) ||
        a.name.toLowerCase().includes(q) ||
        (a.assignedToName && a.assignedToName.toLowerCase().includes(q)) ||
        a.serialNumber.toLowerCase().includes(q)
      );
    }
    return list;
  }

  // KPI calculations
  get totalAssetsCount(): number { return this.allAssets.length; }
  get allocatedAssetsCount(): number { return this.allAssets.filter(a => a.status === 'ALLOCATED').length; }
  get availableAssetsCount(): number { return this.allAssets.filter(a => a.status === 'AVAILABLE').length; }

  submitCreate(): void {
    if (!this.newAsset.assetTag || !this.newAsset.name || !this.newAsset.serialNumber) return;

    this.assetService.createAsset(this.newAsset).subscribe({
      next: (res) => {
        this.showCreateModal = false;
        this.setFeedback(`Asset ${res.data?.assetTag} added to inventory.`);
        this.loadAllAssets();
        this.newAsset = { assetTag: '', name: '', category: 'LAPTOP', serialNumber: '', specifications: '', conditionState: 'NEW', notes: '' };
      },
      error: (err) => {
        this.errorMessage = 'Failed to create asset. Verify tag uniqueness.';
        console.error(err);
      }
    });
  }

  openAllocateModal(asset: CompanyAsset): void {
    this.selectedAssetForAlloc = asset;
    this.allocateForm = {
      assetId: asset.id,
      employeeId: this.employeesList[0]?.id || 1,
      allocatedDate: new Date().toISOString().substring(0, 10),
      notes: ''
    };
    this.showAllocateModal = true;
  }

  submitAllocate(): void {
    if (!this.allocateForm.assetId || !this.allocateForm.employeeId) return;

    this.assetService.allocateAsset(this.allocateForm).subscribe({
      next: (res) => {
        this.showAllocateModal = false;
        this.setFeedback(`Asset allocated successfully.`);
        this.loadAllAssets();
        this.loadMyAssets();
      },
      error: (err) => {
        this.errorMessage = 'Failed to allocate asset.';
        console.error(err);
      }
    });
  }

  returnAsset(asset: CompanyAsset): void {
    if (!confirm(`Confirm return of ${asset.name} (${asset.assetTag}) to inventory?`)) return;

    const req: ReturnAssetRequest = {
      assetId: asset.id,
      returnDate: new Date().toISOString().substring(0, 10),
      conditionState: 'GOOD',
      notes: 'Returned to IT inventory'
    };

    this.assetService.returnAsset(req).subscribe({
      next: (res) => {
        this.setFeedback(`Asset ${asset.assetTag} marked as returned.`);
        this.loadAllAssets();
        this.loadMyAssets();
      },
      error: (err) => {
        this.errorMessage = 'Failed to return asset.';
        console.error(err);
      }
    });
  }

  setFeedback(msg: string): void {
    this.successMessage = msg;
    setTimeout(() => this.successMessage = '', 4500);
  }
}
