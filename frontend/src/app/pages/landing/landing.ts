import { Component, ElementRef, ViewChild, computed } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Header } from '../../components/header/header';
import { DemoGraph, FlowchartGraph } from '../../components/flowchart-graph/flowchart-graph';
import { TokenService } from '../../services/token';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [FormsModule, FlowchartGraph, Header],
  templateUrl: './landing.html',
  styleUrl: './landing.css',
})
export class Landing {
  @ViewChild('heroSection') private heroSection?: ElementRef<HTMLElement>;
  @ViewChild('searchInput') private searchInput?: ElementRef<HTMLInputElement>;

  searchText = '';
  readonly examples = ['Epita', 'Capgemini', 'Airbus', 'Mines'];
  readonly year = new Date().getFullYear();

  readonly features = [
    {
      title: 'Des avis authentiques',
      text: "Stages, alternances, vie étudiante : des retours d'expérience écrits par des étudiants et modérés.",
    },
    {
      title: 'Les liens écoles ↔ entreprises',
      text: 'Découvrez où les étudiants de chaque école partent en stage, et quelles écoles recrutent les entreprises.',
    },
    {
      title: 'Une communauté qui échange',
      text: 'Posez vos questions sur le forum et sauvegardez vos écoles et entreprises favorites.',
    },
  ];

  // Sample graph for the preview: same rendering as the main page graph.
  readonly demoGraph: DemoGraph = {
    center: { type: 'SCHOOL', id: 'demo-epita', name: 'EPITA', ratingAvg: 4.2, reviewCount: 128 },
    neighbors: [
      { id: 'demo-capgemini', name: 'Capgemini', ratingAvg: 3.9, reviewCount: 86 },
      { id: 'demo-thales', name: 'Thales', ratingAvg: 3.8, reviewCount: 54 },
      { id: 'demo-airbus', name: 'Airbus', ratingAvg: 4.4, reviewCount: 72 },
      { id: 'demo-sg', name: 'Société Générale', ratingAvg: 3.4, reviewCount: 31 },
      { id: 'demo-ubisoft', name: 'Ubisoft', ratingAvg: 4.1, reviewCount: 45 },
      { id: 'demo-orange', name: 'Orange', ratingAvg: 3.6, reviewCount: 22 },
      { id: 'demo-datadog', name: 'Datadog', ratingAvg: 4.6, reviewCount: 12 },
    ],
  };

  constructor(
    private router: Router,
    private tokenService: TokenService,
  ) {}

  readonly isLoggedIn = computed(() => this.tokenService.loggedIn());

  onLogin(): void {
    this.router.navigate(['/auth']);
  }

  onProfile(): void {
    const uid = this.tokenService.getUid();
    this.router.navigate(uid ? ['/profile', uid] : ['/auth']);
  }

  scrollToSearch(): void {
    this.heroSection?.nativeElement.scrollIntoView({ behavior: 'smooth', block: 'center' });
    this.searchInput?.nativeElement.focus({ preventScroll: true });
  }

  goTo(path: string): void {
    this.router.navigate([path]);
  }

  onSearch(): void {
    const query = this.searchText.trim();
    this.router.navigate(['/search'], { queryParams: query ? { query } : {} });
  }

  useExample(example: string): void {
    this.searchText = example;
    this.onSearch();
  }
}
