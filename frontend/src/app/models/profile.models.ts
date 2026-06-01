export interface SchoolEntry {
  schoolId: string;
  schoolName: string;
  description: string;
  domains: string[];
  dateStart: string;
  dateEnd: string;
}

export interface CompanyEntry {
  companyId: string;
  companyName: string;
  description: string;
  sector: string;
  dateStart: string;
  dateEnd: string;
}

export type ReviewType = 'school' | 'internship';
export type ReviewStatus = 'published' | 'pending' | 'rejected' | null;

export interface ReviewEntry {
  id: string;
  type: ReviewType;
  entityName: string;
  dateStart: string;
  dateEnd: string;
  ratingGlobal: number;
  content: string;
  anonymous: boolean;
  status: ReviewStatus;
  rejectionReason: string | null;
}

export type MessageStatus = 'visible' | 'pending' | 'hidden' | null;

export interface MessageEntry {
  id: string;
  content: string;
  threadTitle: string;
  entityName: string;
  anonymous: boolean;
  status: MessageStatus;
  createdAt: string;
}

export interface UserProfile {
  uid: string;
  displayName: string;
  schools: SchoolEntry[];
  companies: CompanyEntry[];
  reviews: ReviewEntry[];
  messages: MessageEntry[];
}
