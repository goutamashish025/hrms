import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MultiBranchService, CurrencyRateItem, ConvertCurrencyResponse } from '../../../core/services/multi-branch.service';
import { GeofenceService, OfficeBranchItem } from '../../../core/services/geofence.service';

@Component({
  selector: 'app-branches',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './branches.html',
  styleUrls: ['./branches.scss']
})
export class BranchesComponent implements OnInit {
  private multiBranchService = inject(MultiBranchService);
  private geofenceService = inject(GeofenceService);

  branches: OfficeBranchItem[] = [];
  currencies: CurrencyRateItem[] = [];

  // Live Currency Converter Calculator
  sourceAmount: number = 100000;
  fromCurrency: string = 'INR';
  toCurrency: string = 'USD';
  conversionResult: ConvertCurrencyResponse | null = null;
  converting: boolean = false;

  totalEmployees: number = 0;

  ngOnInit(): void {
    this.loadBranches();
    this.loadCurrencies();
  }

  loadBranches(): void {
    this.geofenceService.getBranches().subscribe({
      next: (res) => {
        if (res?.data) {
          this.branches = res.data;
          this.totalEmployees = this.branches.reduce((acc, b) => acc + (b.employeeCount || 0), 0);
        }
      },
      error: (err) => console.error('Failed to load branches', err)
    });
  }

  loadCurrencies(): void {
    this.multiBranchService.getCurrencies().subscribe({
      next: (res) => {
        if (res?.data) {
          this.currencies = res.data;
          this.performConversion();
        }
      },
      error: (err) => console.error('Failed to load currencies', err)
    });
  }

  performConversion(): void {
    if (!this.sourceAmount || !this.fromCurrency || !this.toCurrency) return;
    this.converting = true;
    this.multiBranchService.convert(this.sourceAmount, this.fromCurrency, this.toCurrency).subscribe({
      next: (res) => {
        this.converting = false;
        if (res?.data) {
          this.conversionResult = res.data;
        }
      },
      error: (err) => {
        this.converting = false;
        console.error('Conversion failed', err);
      }
    });
  }

  getCountryFlag(country: string): string {
    switch (country?.toLowerCase()) {
      case 'india': return '🇮🇳';
      case 'usa':
      case 'united states': return '🇺🇸';
      case 'singapore': return '🇸🇬';
      case 'germany': return '🇩🇪';
      case 'uk':
      case 'united kingdom': return '🇬🇧';
      default: return '🌐';
    }
  }
}
