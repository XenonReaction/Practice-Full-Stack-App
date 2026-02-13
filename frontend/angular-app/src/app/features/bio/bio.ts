import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { BioService } from '../../core/services/bio.service';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-bio',
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule
  ],
  templateUrl: './bio.html',
  styleUrl: './bio.scss',
})
export class Bio implements OnInit {
  bioForm: FormGroup;
  loading = false;
  successMessage = '';
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private bioService: BioService,
    private authService: AuthService,
    private router: Router
  ) {
    this.bioForm = this.fb.group({
      content: ['', [Validators.required, Validators.minLength(10)]]
    });
  }

  ngOnInit(): void {
    const userId = this.authService.getUserId();
    if (userId) {
      this.bioService.getBioByUserId(userId).subscribe({
        next: (bio) => {
          this.bioForm.patchValue({ content: bio.content });
        },
        error: () => {
          // Bio doesn't exist yet, that's okay
        }
      });
    }
  }

  onSubmit(): void {
    const userId = this.authService.getUserId();
    if (this.bioForm.valid && userId) {
      this.loading = true;
      this.successMessage = '';
      this.errorMessage = '';

      const request = {
        userId: userId,
        content: this.bioForm.value.content
      };

      this.bioService.createOrUpdateBio(request).subscribe({
        next: () => {
          this.successMessage = 'Bio saved successfully!';
          this.loading = false;
        },
        error: (error) => {
          this.errorMessage = 'Failed to save bio';
          this.loading = false;
        }
      });
    }
  }

  goHome(): void {
    this.router.navigate(['/home']);
  }
}
