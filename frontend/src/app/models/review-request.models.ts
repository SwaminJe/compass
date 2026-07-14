export type InternshipType = 'stage' | 'alternance';

export type SalaryRange =
  | 'none'
  | 'less_than_500'
  | 'between_500_and_800'
  | 'between_800_and_1200'
  | 'between_1200_and_1500'
  | 'more_than_1500';

export interface CreateSchoolReviewRequest {
  schoolId: string;
  dateStart: string;
  dateEnd: string;
  title: string;
  content: string;
  ratingGlobal: number;
  ratingCourses: number;
  ratingJobMarket?: number;
  ratingTeaching?: number;
  ratingWorkload?: number;
  ratingFaculty?: number;
  program?: string;
  anonymous: boolean;
}

export interface CreateInternshipReviewRequest {
  companyId: string;
  schoolId?: string;
  dateStart: string;
  dateEnd: string;
  title: string;
  content: string;
  ratingGlobal: number;
  position: string;
  type: InternshipType;
  durationWeeks: number;
  searchDurationWeeks?: number;
  ratingAtmosphere: number;
  ratingSupervision?: number;
  ratingTasks?: number;
  salaryRange?: SalaryRange;
  anonymous: boolean;
}

export interface ReviewDraft {
  dateStart?: string;
  dateEnd?: string;
  title?: string;
  content?: string;
  anonymous: boolean;
  ratingGlobal?: number;
  ratingCourses?: number;
  ratingJobMarket?: number;
  ratingTeaching?: number;
  ratingWorkload?: number;
  ratingFaculty?: number;
  program?: string;
  position?: string;
  type?: InternshipType;
  durationWeeks?: number;
  searchDurationWeeks?: number;
  ratingAtmosphere?: number;
  ratingSupervision?: number;
  ratingTasks?: number;
  salaryRange?: SalaryRange;
}

export const SCHOOL_RATING_LABELS = {
  ratingGlobal: 'Quelle note globale donnez-vous à cette école ?',
  ratingCourses: 'Que pensez-vous de la qualité des cours ?',
  ratingJobMarket: "Que pensez-vous de l'insertion professionnelle ?",
  ratingTeaching: "Que pensez-vous de la qualité de l'enseignement ?",
  ratingWorkload: 'Que pensez-vous de la charge de travail ?',
  ratingFaculty: 'Que pensez-vous du corps enseignant ?',
} as const;

export const INTERNSHIP_RATING_LABELS = {
  ratingGlobal: 'Quelle note globale donnez-vous à ce stage/cette alternance ?',
  ratingAtmosphere: "Que pensez-vous de l'ambiance de travail ?",
  ratingSupervision: "Que pensez-vous de l'encadrement ?",
  ratingTasks: 'Que pensez-vous des missions confiées ?',
} as const;

export const SALARY_RANGE_LABELS: Record<SalaryRange, string> = {
  none: 'Aucune rémunération',
  less_than_500: 'Moins de 500 € / mois',
  between_500_and_800: '500 € - 800 € / mois',
  between_800_and_1200: '800 € - 1200 € / mois',
  between_1200_and_1500: '1200 € - 1500 € / mois',
  more_than_1500: 'Plus de 1500 € / mois',
};
