import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { faHeart } from '@fortawesome/free-solid-svg-icons';
import { catchError } from 'rxjs';
import { Property } from '../../shared/models/property.model';
import {
  ApiResponse,
  PropertiesApiResponse,
  ReviewsApiResponse,
  UserApiResponse,
} from '../../shared/models/apiResponse.model';
import { HousingService } from '../../shared/services/housing';
import { ErrorService } from '../../shared/services/error';
import { UserService } from '../../shared/services/user';
import { InvitationService } from '../../shared/services/invitation';
import { ReviewService } from '../../shared/services/review';

@Component({
  selector: 'app-advertisements',
  standalone: true,
  imports: [FormsModule, FontAwesomeModule],
  templateUrl: './advertisements.html',
  styleUrl: './advertisements.css',
})
export class Advertisements implements OnInit {
  housingService = inject(HousingService);
  errorService = inject(ErrorService);
  userService = inject(UserService);
  invitationService = inject(InvitationService);
  reviewService = inject(ReviewService);

  properties: Property[] = [];
  filteredProperties: Property[] = [];
  favorites: Property[] = [];

  currentUserEmail: string = '';

  faHeart = faHeart;

  searchTitle: string = '';
  minPrice: number | null = null;
  maxPrice: number | null = null;
  minArea: number | null = null;
  maxArea: number | null = null;
  selectedRooms: number[] = [];
  roomOptions = [1, 2, 3, 4, 5];
  sortOption: string = 'default';

  ngOnInit() {
    this.userService.getMyData().subscribe({
      next: (response) => {
        if (response.errorCode === 0) {
          this.currentUserEmail = response.user.email;
        }
        this.getFavorites();
      },
      error: (err) => {
        console.error('Błąd pobierania danych użytkownika', err);
        this.getFavorites();
      },
    });
  }

  getFavorites() {
    (this.housingService as any)
      .getFavorites()
      .pipe(
        catchError((error) => {
          return [];
        })
      )
      .subscribe((response: PropertiesApiResponse) => {
        if (response?.errorCode == 0) {
          this.favorites = response.properties || [];
        }
        this.getAdvertisements();
      });
  }

  getAdvertisements() {
    this.housingService
      .getAdvertisements()
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd pobierania ogłoszeń', error);
          return [];
        })
      )
      .subscribe((response: PropertiesApiResponse) => this.getAdvertisementsCallback(response));
  }

  getAdvertisementsCallback(response?: PropertiesApiResponse) {
    if (response?.errorCode == 0) {
      let allProperties = response.properties || [];

      allProperties = allProperties.filter((p) => p.ownerEmail !== this.currentUserEmail);

      const favoriteIds = new Set(this.favorites.map((f) => f.id));
      allProperties.forEach((property) => {
        property.favorite = favoriteIds.has(property.id);

        if (property.id) {
          this.fetchRatingForProperty(property);
        }
      });

      this.properties = allProperties;
      this.applyFiltersAndSort();
    }
  }

  fetchRatingForProperty(property: Property) {
    this.reviewService.getReviews(property.id!).subscribe((response: ReviewsApiResponse) => {
      if (response.errorCode === 0) {
        property.averageRating = response.averageRating;
      }
    });
  }

  applyFiltersAndSort() {
    let result = [...this.properties];

    result = result.filter((prop) => {
      const query = this.searchTitle.toLowerCase();
      const matchesSearch =
        !this.searchTitle ||
        prop.title?.toLowerCase().includes(query) ||
        prop.address?.city?.toLowerCase().includes(query);

      const price = prop.price ?? 0;
      const matchesMinPrice = this.minPrice === null || price >= this.minPrice;
      const matchesMaxPrice = this.maxPrice === null || price <= this.maxPrice;

      const area = prop.area ?? 0;
      const matchesMinArea = this.minArea === null || area >= this.minArea;
      const matchesMaxArea = this.maxArea === null || area <= this.maxArea;

      const roomCount = prop.roomCount ?? 0;
      const matchesRooms =
        this.selectedRooms.length === 0 ||
        this.selectedRooms.some((num) => {
          if (num === 5) {
            return roomCount >= 5;
          }
          return roomCount === num;
        });

      return (
        matchesSearch &&
        matchesMinPrice &&
        matchesMaxPrice &&
        matchesMinArea &&
        matchesMaxArea &&
        matchesRooms
      );
    });

    result.sort((a, b) => {
      const favoriteDiff = Number(b.favorite) - Number(a.favorite);
      if (favoriteDiff !== 0) return favoriteDiff;

      const promotedDiff = Number(b.promoted) - Number(a.promoted);
      if (promotedDiff !== 0) return promotedDiff;

      switch (this.sortOption) {
        case 'priceAsc':
          return (a.price ?? 0) - (b.price ?? 0);
        case 'priceDesc':
          return (b.price ?? 0) - (a.price ?? 0);
        case 'areaAsc':
          return (a.area ?? 0) - (b.area ?? 0);
        case 'areaDesc':
          return (b.area ?? 0) - (a.area ?? 0);
        default:
          return 0;
      }
    });

    this.filteredProperties = result;
    console.log(this.properties);
  }

  toggleRoomFilter(count: number) {
    if (this.selectedRooms.includes(count)) {
      this.selectedRooms = this.selectedRooms.filter((r) => r !== count);
    } else {
      this.selectedRooms.push(count);
    }
    this.applyFiltersAndSort();
  }

  sendInvitation(property: Property) {
    this.userService
      .getMyData()
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd pobierania danych użytkownika', error);
          return [];
        })
      )
      .subscribe((response: UserApiResponse) => this.sendInvitationCallback(property, response));
  }

  sendInvitationCallback(property: Property, response?: UserApiResponse) {
    if (response?.errorCode == 0) {
      this.invitationService
        .sendInvitation(property.id)
        .pipe(
          catchError((error) => {
            this.errorService.onError('Błąd: nie udało się wysłać zaproszenia', error);
            return [];
          })
        )
        .subscribe((invitationResponse: ApiResponse) => this.sendCallBack(invitationResponse));
    }
  }

  sendCallBack(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      alert('Twoje zgłoszenie zostało wysłane do właściciela!');
    }
  }

  favorite(id: number | undefined) {
    if (!id) return;

    (this.housingService as any)
      .addToFavorite(id)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd dodawania mieszkania do ulubionych', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.favoriteCallback(response));
  }

  favoriteCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      this.getFavorites();
    }
  }
}
