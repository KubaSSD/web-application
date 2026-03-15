import { TestBed } from '@angular/core/testing';

import { Invitation } from './invitation';

describe('Invitation', () => {
  let service: Invitation;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Invitation);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
