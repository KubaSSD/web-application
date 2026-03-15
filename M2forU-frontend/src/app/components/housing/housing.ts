import { Component, inject, OnInit, ViewChild, ElementRef, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Property } from '../../shared/models/property.model';
import {
  faCircleInfo,
  faHouseChimneyMedical,
  faPenToSquare,
  faPlus,
  faTrash,
  faSpinner,
  faExchangeAlt,
  faCrown,
} from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { AuthService } from '../../shared/services/auth';
import { HousingService } from '../../shared/services/housing';
import { catchError } from 'rxjs';
import {
  ApiResponse,
  GroupsApiResponse,
  PropertiesApiResponse,
} from '../../shared/models/apiResponse.model';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { PropertyGroupService } from '../../shared/services/property-group';
import { GroupData } from '../../shared/models/general.model';
import { ErrorService } from '../../shared/services/error';

declare var bootstrap: any;

@Component({
  selector: 'app-housing',
  standalone: true,
  imports: [FontAwesomeModule, RouterModule, CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './housing.html',
  styleUrl: './housing.css',
})
export class Housing implements OnInit, AfterViewInit {
  @ViewChild('groupModalElement') groupModalElement!: ElementRef;
  @ViewChild('addModalElement') addModalElement!: ElementRef;
  @ViewChild('areaText') textAreaRef!: ElementRef<HTMLTextAreaElement>;

  authService = inject(AuthService);
  housingService = inject(HousingService);
  errorService = inject(ErrorService);
  groupService = inject(PropertyGroupService);
  router = inject(Router);
  route = inject(ActivatedRoute);
  fb = inject(FormBuilder);

  groupForm = this.fb.nonNullable.group({
    name: ['', Validators.required],
    description: ['', Validators.required],
  });

  faPlus = faPlus;
  faEdit = faPenToSquare;
  faTrash = faTrash;
  faAddProperty = faHouseChimneyMedical;
  faCircleInfo = faCircleInfo;
  faSpinner = faSpinner;
  faSwap = faExchangeAlt;
  faCrown = faCrown;

  properties: Property[] = [];
  groups: GroupData[] = [];

  isLoading: boolean = false;
  isOwnerView: boolean = true;
  selectedGroupName: number | undefined = 0;
  selectedGroupToDelete: number = 0;
  currentPropertyId: number | undefined = 0;

  ngOnInit() {
    const view = this.route.snapshot.queryParams['view'];
    if (view === 'tenant') {
      this.isOwnerView = false;
      this.getRentedProperties();
    } else {
      this.isOwnerView = true;
      this.getGroups();
      this.getProperties();
    }
  }

  ngAfterViewInit() {
    if (this.groupModalElement) {
      this.groupModalElement.nativeElement.addEventListener('hidden.bs.modal', () => {
        this.textAreaRef.nativeElement.value = '';
      });
    }
  }

  toggleView() {
    this.isOwnerView = !this.isOwnerView;
    if (!this.isOwnerView) {
      this.getRentedProperties();
    }
    if (this.isOwnerView) {
      this.getProperties();
    }
  }

  getProperties() {
    this.isLoading = true;
    this.housingService
      .getOwnedProperties()
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd pobierania danych', error);
          return [];
        })
      )
      .subscribe((response: any) => this.getPropertiesCallback(response));
  }

  getPropertiesCallback(response?: PropertiesApiResponse) {
    this.isLoading = false;
    if (response?.errorCode == 0) {
      this.properties = response?.properties;
      console.log(this.properties);
    }
  }

  getRentedProperties() {
    this.isLoading = true;
    this.housingService
      .getRentedProperties()
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd pobierania danych', error);
          return [];
        })
      )
      .subscribe((response: any) => this.getPropertiesCallback(response));
  }

  deleteProperty(id: number | undefined) {
    this.housingService
      .deleteProperty(id!)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd usuwania danych', error);
          return [];
        })
      )
      .subscribe((response: any) => this.deletePropertyCallback(response));
  }

  deletePropertyCallback(response?: PropertiesApiResponse) {
    if (response?.errorCode == 0) {
      this.getProperties();
    }
  }

  editProperty(id: number | undefined) {
    this.router.navigate(['add'], {
      relativeTo: this.route,
      queryParams: { editMode: true, id: id },
    });
  }

  goToInfo(id: number | undefined) {
    this.router.navigate(['info'], {
      relativeTo: this.route,
      queryParams: { id: id },
    });
  }

  goToInfoForTenant(id: number | undefined) {
    this.router.navigate(['tenant-info'], {
      relativeTo: this.route,
      queryParams: { id: id },
    });
  }

  promoteHouse(id: number | undefined) {
    this.housingService
      .promote(id!)
      .pipe(
        catchError((error) => {
          this.onPromoteHouseError(error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.promoteHouseCallback(response));
  }

  promoteHouseCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      this.getProperties();
      alert('Mieszkanie zostało wypromowane!');
    }
  }

  onPromoteHouseError(error?: any) {
    console.error('Błąd promowania mieszkania', error);
    alert('Nie udało się włączyć promowania.');
  }

  addGroup() {
    const groupData: GroupData = this.groupForm.getRawValue();

    this.groupService
      .addGroup(groupData)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd dodawania grupy', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.addGroupCallback(response));
  }

  addGroupCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      this.getGroups();
    }
  }

  getGroups() {
    this.groupService
      .getGroups()
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd pobierania grup', error);
          return [];
        })
      )
      .subscribe((response: GroupsApiResponse) => this.getGroupsCallback(response));
  }

  getGroupsCallback(response?: GroupsApiResponse) {
    if (response?.errorCode == 0) {
      this.groups = response.groups;
    }
  }

  openAdd(id: number | undefined) {
    this.currentPropertyId = id;

    if (this.groups.length > 0) {
      this.selectedGroupName = this.groups[0].id;
    }

    const modal = new bootstrap.Modal(this.addModalElement.nativeElement);
    modal.show();
  }

  addToGroup() {
    this.groupService
      .addToGroup(this.currentPropertyId, this.selectedGroupName)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd dodawania do grupy', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.addToGroupCallback(response));
  }

  addToGroupCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      console.log('Co sie stalo: ', this.getProperties());
    }
  }

  removeFromGroup(id: number | undefined) {
    this.groupService
      .removeFromGroup(id)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd usuwania mieszkania z grupy', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.removeFromGroupCallback(response));
  }

  removeFromGroupCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      console.log('Usunięto z grupy');
      this.getProperties();
    }
  }

  goToStats(groupId: number | undefined) {
    this.router.navigate(['stats'], {
      relativeTo: this.route,
      queryParams: { groupId: groupId },
    });
  }

  getGroupName(id: number | undefined) {
    let name = '';
    this.groups.forEach((group) => {
      if (group.id == id) {
        name = group.name;
      }
    });
    return name;
  }

  deleteGroup() {
    this.groupService
      .deleteGroup(this.selectedGroupToDelete)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd usuwania grupy', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.deleteGroupCallback(response));
  }

  deleteGroupCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      this.getGroups();
      this.getProperties();
    }
  }
}
