import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class LoadingService {
  private subject = new BehaviorSubject<boolean>(false);
  isLoading$ = this.subject.asObservable();

  show() { this.subject.next(true); }
  hide() { this.subject.next(false); }
}
