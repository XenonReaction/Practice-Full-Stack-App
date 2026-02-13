import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Bio, CreateBioRequest } from '../models/bio.model';

@Injectable({
  providedIn: 'root'
})
export class BioService {
  constructor(private http: HttpClient) {}

  createOrUpdateBio(request: CreateBioRequest): Observable<Bio> {
    return this.http.post<Bio>(`${environment.apiUrl}/api/bios`, request);
  }

  getBioByUserId(userId: string): Observable<Bio> {
    return this.http.get<Bio>(`${environment.apiUrl}/api/bios/user/${userId}`);
  }
}
