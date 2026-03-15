import { Component, inject } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from "@angular/forms";
import { Property } from '../../shared/models/property.model';
import { HousingService } from '../../shared/services/housing';
import { catchError } from 'rxjs';
import { ApiResponse, PropertyApiResponse } from '../../shared/models/apiResponse.model';
import { ActivatedRoute, Router } from '@angular/router';

@Component({
  selector: 'app-housing-add',
  imports: [FormsModule, ReactiveFormsModule],
  templateUrl: './housing-add.html',
  styleUrl: './housing-add.css',
})
export class HousingAdd {

  fb = inject(FormBuilder);
  housingService = inject(HousingService);
  route = inject(ActivatedRoute);
  router = inject(Router);

  propertyForm = this.fb.group({
    title: ['', Validators.required],
    description: ['', Validators.required],
    price: [null as any, Validators.required],
    area: [null as any, Validators.required],
    roomCount: [null as any, Validators.required],
    city: ['', Validators.required],
    street: ['', Validators.required],
    zipCode: ['', Validators.required],
    houseNumber: ['', Validators.required],
  });

  propertyData: Property = {
    title: '',
    description: '',
    price: 0,
    area: 0,
    roomCount: 0,
    address: {
      city: '',
      street: '',
      zipCode: '',
      houseNumber: ''
    },
    active: false,
    promoted: false
  };

  editMode: boolean = false;
  id: number = -1;

  get title(){
    return this.propertyForm.get('title');
  }
  get description(){
    return this.propertyForm.get('description');
  }
  get price(){
    return this.propertyForm.get('price');
  }
  get area(){
    return this.propertyForm.get('area');
  }
  get roomCount(){
    return this.propertyForm.get('roomCount');
  }
  get city(){
    return this.propertyForm.get('city');
  }
  get street(){
    return this.propertyForm.get('street');
  }
  get zipCode(){
    return this.propertyForm.get('zipCode');
  }
  get houseNumber(){
    return this.propertyForm.get('houseNumber');
  }

  ngOnInit(){
    this.route.queryParams.subscribe(params => {
      this.editMode = params['editMode'] == 'true' ? true : false
      if(this.editMode){
        this.id = params['id']
        this.getPropertyData(this.id)
      }
    });
  }

  addProperty(){
    const propertyData: Property = {
      title: this.title?.value ? this.title.value : null,
      description: this.description?.value ? this.description.value : null,
      price: this.price?.value ? Number(this.price.value) : null,
      area: this.area?.value ? Number(this.area.value) : null,
      roomCount: this.roomCount?.value ? Number(this.roomCount.value) : null,
      address: {
        city: this.city?.value ? this.city.value : null,
        street: this.street?.value ? this.street.value : null,
        zipCode: this.zipCode?.value ? this.zipCode.value : null,
        houseNumber: this.houseNumber?.value ? this.houseNumber.value : null,
      },
      active: false,
      promoted: false
    }

    this.housingService.addProperty(propertyData)
      .pipe(catchError(error => {
        this.onAddPropertyError(error)
        return [];
      }))
      .subscribe((response: ApiResponse) => this.addPropertyCallback(response));
  }

  addPropertyCallback(response?: ApiResponse){
    if(response?.errorCode == 0){
      this.router.navigate(['/housing'])
    }
  }

  onAddPropertyError(error?: any) {
    console.error("Błąd dodawania mieszkania", error);
  }

  getPropertyData(id: number){
    this.housingService.getPropertyData(id)
      .pipe(catchError(error => {
        this.onAddPropertyError(error)
        return [];
      }))
      .subscribe((response: PropertyApiResponse) => this.getPropertyDataCallback(response));
  }

  getPropertyDataCallback(response?: PropertyApiResponse){
    if(response?.errorCode == 0){
      this.propertyData = response?.property
      this.propertyForm.patchValue({
        title: this.propertyData.title ? this.propertyData.title : '',
        description: this.propertyData.description ? this.propertyData.description : '',
        price: this.propertyData.price ?? null,
        area: this.propertyData.area ?? null,
        roomCount: this.propertyData.roomCount ?? null,
        city: this.propertyData.address?.city ? this.propertyData.address.city : '',
        street: this.propertyData.address?.street ? this.propertyData.address.street : '',
        zipCode: this.propertyData.address?.zipCode ? this.propertyData.address.zipCode : '',
        houseNumber: this.propertyData.address?.houseNumber ? this.propertyData.address.houseNumber : ''
      });
    }
  }

  onGetPropertyDataError(error?: any) {
    console.error("Błąd pobierania danych", error);
  }

  editProperty(){
    const propertyData: Property = {
      title: this.title?.value ? this.title.value : null,
      description: this.description?.value ? this.description.value : null,
      price: this.price?.value ? Number(this.price.value) : null,
      area: this.area?.value ? Number(this.area.value) : null,
      roomCount: this.roomCount?.value ? Number(this.roomCount.value) : null,
      address: {
        city: this.city?.value ? this.city.value : null,
        street: this.street?.value ? this.street.value : null,
        zipCode: this.zipCode?.value ? this.zipCode.value : null,
        houseNumber: this.houseNumber?.value ? this.houseNumber.value : null,
      },
      promoted: this.propertyData.promoted,
      active: this.propertyData.active
    }

    this.housingService.editProperty(this.id, propertyData)
      .pipe(catchError(error => {
        this.onAddPropertyError(error)
        return [];
      }))
      .subscribe((response: ApiResponse) => this.editPropertyCallback(response));
  }

  editPropertyCallback(response?: ApiResponse){
    if(response?.errorCode == 0){
      this.router.navigate(['/housing'])
    }
  }

  onEditPropertyError(error?: any) {
    console.error("Błąd modyfikacji danych", error);
  }

  resetForm(){
    this.propertyForm.reset();
  }
}
