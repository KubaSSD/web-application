import { TestBed } from '@angular/core/testing';

import { PropertyGroup } from './property-group';

describe('PropertyGroup', () => {
  let service: PropertyGroup;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PropertyGroup);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
