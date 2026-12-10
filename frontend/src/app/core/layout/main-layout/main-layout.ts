import { Component, computed, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { UserRole } from '../../models/auth.models';

const ROLE_LABELS: Record<UserRole, string> = {
  SENDER: 'Sender',
  COURIER: 'Courier',
  ADMIN: 'Admin',
};

@Component({
  selector: 'app-main-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './main-layout.html',
  styleUrl: './main-layout.scss',
})
export class MainLayout {
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);

  protected readonly roleLabel = computed(() => {
    const user = this.auth.currentUser();
    return user ? ROLE_LABELS[user.role] : '';
  });

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}