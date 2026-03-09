export interface CompanyRegisterRequest {
  companyName: string;
  email: string;
  mobileNumber?: string;
  address?: string;
  password: string;
  confirmPassword: string;
}

export interface CompanyLoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  email: string;
  companyId: number;
  companyName: string;
  role: string;
}

export interface CompanyProfile {
  id: number;
  companyName: string;
  email: string;
  mobileNumber?: string;
  address?: string;
  gstNumber?: string;
  contactPerson?: string;
  logoPath?: string;
  createdAt: string;
}
