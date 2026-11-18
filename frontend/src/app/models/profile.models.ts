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

export type Gender = 'homme' | 'femme' | 'autre';

export interface UserProfile {
  uid: string;
  displayName: string;
  /** Data URL (data:image/<jpeg|png|webp>;base64,...) or null. */
  profilePicture: string | null;
  description: string | null;
  /** YYYY-MM-DD */
  birthDate: string | null;
  gender: Gender | null;
  currentJobPosition: string | null;
  schools: SchoolEntry[];
  companies: CompanyEntry[];
  reviews: ReviewEntry[];
  messages: MessageEntry[];
}

/**
 * Body of PUT /users/me. A missing field is left untouched, an empty string
 * clears it.
 */
export interface ProfileUpdate {
  displayName?: string;
  profilePicture?: string;
  description?: string;
  birthDate?: string;
  gender?: Gender | '';
  currentJobPosition?: string;
}

/** Account returned by PUT /users/me. */
export interface AccountResponse {
  uid: string;
  displayName: string;
  profilePicture: string | null;
  description: string | null;
  birthDate: string | null;
  gender: Gender | null;
  currentJobPosition: string | null;
}

export const PROFILE_DESCRIPTION_MAX_LENGTH = 500;
export const PROFILE_JOB_POSITION_MAX_LENGTH = 50;
