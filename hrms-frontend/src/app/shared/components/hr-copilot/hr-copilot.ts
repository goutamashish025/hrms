import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CopilotService, CopilotQueryResponse, CopilotRiskItem } from '../../../core/services/copilot.service';

export interface ChatMessage {
  sender: 'user' | 'copilot';
  text: string;
  responseObj?: CopilotQueryResponse;
  timestamp: Date;
}

@Component({
  selector: 'app-hr-copilot',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './hr-copilot.html',
  styleUrls: ['./hr-copilot.scss']
})
export class HrCopilotComponent implements OnInit {
  private copilotService = inject(CopilotService);
  private router = inject(Router);

  isOpen = false;
  userInput = '';
  loading = false;

  messages: ChatMessage[] = [];

  quickPrompts = [
    'Who is at high attrition flight risk?',
    'Show underpaid staff in Engineering',
    'Generate promotion order',
    'What is our organization span of control?'
  ];

  ngOnInit(): void {
    this.messages.push({
      sender: 'copilot',
      text: '👋 Hello! I am your **Enterprise HR AI Copilot**. How can I assist you with talent heuristics, pay equity, or workforce topology today?',
      timestamp: new Date()
    });
  }

  toggleCopilot(): void {
    this.isOpen = !this.isOpen;
  }

  sendQuery(text?: string): void {
    const q = text || this.userInput;
    if (!q || !q.trim()) return;

    this.messages.push({
      sender: 'user',
      text: q,
      timestamp: new Date()
    });
    this.userInput = '';
    this.loading = true;

    this.copilotService.ask(q).subscribe({
      next: (res) => {
        this.loading = false;
        if (res && res.data) {
          const resp: CopilotQueryResponse = res.data;
          this.messages.push({
            sender: 'copilot',
            text: resp.answer,
            responseObj: resp,
            timestamp: new Date()
          });
        }
      },
      error: () => {
        this.loading = false;
        this.messages.push({
          sender: 'copilot',
          text: 'I encountered an error querying organization intelligence. Please try again.',
          timestamp: new Date()
        });
      }
    });
  }

  navigateToAction(url: string): void {
    this.isOpen = false;
    this.router.navigateByUrl(url);
  }
}
