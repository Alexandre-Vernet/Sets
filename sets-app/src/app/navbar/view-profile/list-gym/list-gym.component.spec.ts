import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ListGymComponent } from './list-gym.component';
import { GymService } from '../../../services/gym.service';
import { AlertService } from '../../../services/alert.service';
import { Gym } from '../../../../interfaces/gym';

describe('ListGymComponent', () => {
    let fixture: ComponentFixture<ListGymComponent>;
    let component: ListGymComponent;
    let httpMock: HttpTestingController;
    let gymService: GymService;

    const user = { id: 1, email: 'a@b.com' };
    const gyms: Gym[] = [
        { id: 1, name: 'Basic Fit', active: true, user },
        { id: 2, name: 'Salle fermée', active: false, user }
    ];

    function flushInitialLoad(gymsToReturn: Gym[] = gyms) {
        fixture.detectChanges();
        httpMock.expectOne(r => r.url === gymService.gymUrl).flush(gymsToReturn);
    }

    beforeEach(() => {
        TestBed.configureTestingModule({
            imports: [ListGymComponent],
            providers: [provideHttpClient(), provideHttpClientTesting()]
        });

        fixture = TestBed.createComponent(ListGymComponent);
        component = fixture.componentInstance;
        httpMock = TestBed.inject(HttpTestingController);
        gymService = TestBed.inject(GymService);
    });

    afterEach(() => {
        httpMock.verify();
    });

    describe('initial load', () => {
        it('shows the loading skeleton until the gyms arrive, then shows the list including inactive gyms', () => {
            fixture.detectChanges();

            expect(component['loading']()).toBe(true);

            const req = httpMock.expectOne(r => r.url === gymService.gymUrl);
            expect(req.request.params.get('includeInactive')).toBe('true');
            req.flush(gyms);

            expect(component['loading']()).toBe(false);
            expect(component['gyms']()).toEqual(gyms);
        });

        it('keeps an empty list when there is no gym', () => {
            flushInitialLoad([]);

            expect(component['loading']()).toBe(false);
            expect(component['gyms']()).toEqual([]);
        });

        it('stops showing the loading skeleton and shows an error alert when the load fails', () => {
            fixture.detectChanges();
            const alertService = TestBed.inject(AlertService);

            httpMock.expectOne(r => r.url === gymService.gymUrl)
                .flush('error', { status: 500, statusText: 'Server error' });

            expect(component['loading']()).toBe(false);
            expect(alertService.alert()?.severity).toBe('error');
        });
    });

    describe('add', () => {
        beforeEach(() => {
            flushInitialLoad();
        });

        it('openAddForm() opens the form with an empty name', () => {
            component['openRenameForm'](gyms[0]);

            component['openAddForm']();

            expect(component['formOpen']()).toBe(true);
            expect(component['editingGym']()).toBeNull();
            expect(component['formGroup'].controls.name.value).toBe('');
        });

        it('adds the gym to the list and closes the form on success', () => {
            const alertService = TestBed.inject(AlertService);
            component['openAddForm']();
            component['formGroup'].controls.name.setValue('New gym');

            component['submitForm']();

            const req = httpMock.expectOne(gymService.gymUrl);
            expect(req.request.method).toBe('POST');
            expect(req.request.body).toEqual({ name: 'New gym' });
            req.flush({ id: 3, name: 'New gym', active: true, user });

            expect(component['gyms']()).toEqual([...gyms, { id: 3, name: 'New gym', active: true, user }]);
            expect(component['formOpen']()).toBe(false);
            expect(alertService.alert()?.severity).toBe('success');
        });

        it('sets a field error on the name control when the gym name is a duplicate (409 DUPLICATE_GYM)', () => {
            component['openAddForm']();
            component['formGroup'].controls.name.setValue('Basic Fit');

            component['submitForm']();

            httpMock.expectOne(gymService.gymUrl).flush(
                { message: 'Ce nom de salle existe déjà', errorCode: 'DUPLICATE_GYM', type: 'BUSINESS' },
                { status: 409, statusText: 'Conflict' }
            );

            expect(component['formGroup'].controls.name.hasError('duplicateGym')).toBe(true);
            expect(component['formOpen']()).toBe(true);
            expect(component['gyms']()).toEqual(gyms);
        });

        it('does not call the API when the name is blank', () => {
            component['openAddForm']();
            component['formGroup'].controls.name.setValue('   ');

            component['submitForm']();

            httpMock.expectNone(gymService.gymUrl);
        });
    });

    describe('rename', () => {
        beforeEach(() => {
            flushInitialLoad();
        });

        it('openRenameForm() opens the form pre-filled with the gym name', () => {
            component['openRenameForm'](gyms[0]);

            expect(component['formOpen']()).toBe(true);
            expect(component['editingGym']()).toEqual(gyms[0]);
            expect(component['formGroup'].controls.name.value).toBe('Basic Fit');
        });

        it('updates the gym in the list and closes the form on success', () => {
            const alertService = TestBed.inject(AlertService);
            component['openRenameForm'](gyms[0]);
            component['formGroup'].controls.name.setValue('Renamed gym');

            component['submitForm']();

            const req = httpMock.expectOne(`${ gymService.gymUrl }/1`);
            expect(req.request.method).toBe('PATCH');
            expect(req.request.body).toEqual({ name: 'Renamed gym' });
            req.flush({ id: 1, name: 'Renamed gym', active: true, user });

            expect(component['gyms']()).toEqual([{ id: 1, name: 'Renamed gym', active: true, user }, gyms[1]]);
            expect(component['formOpen']()).toBe(false);
            expect(alertService.alert()?.severity).toBe('success');
        });

        it('shows an error alert when the gym cannot be found (404 GYM_NOT_FOUND)', () => {
            const alertService = TestBed.inject(AlertService);
            component['openRenameForm'](gyms[0]);
            component['formGroup'].controls.name.setValue('Renamed gym');

            component['submitForm']();

            httpMock.expectOne(`${ gymService.gymUrl }/1`).flush(
                { message: 'Cette salle n\'existe pas', errorCode: 'GYM_NOT_FOUND', type: 'BUSINESS' },
                { status: 404, statusText: 'Not Found' }
            );

            expect(alertService.alert()?.severity).toBe('error');
            expect(alertService.alert()?.message).toBe('Cette salle n\'existe pas');
        });
    });

    describe('deactivate', () => {
        beforeEach(() => {
            flushInitialLoad();
        });

        it('onToggleActive(gym, false) sets the pending deactivation without calling the API', () => {
            component['onToggleActive'](gyms[0], false);

            expect(component['pendingDeactivation']()).toEqual(gyms[0]);
            httpMock.expectNone(`${ gymService.gymUrl }/1`);
        });

        it('cancelDeactivate() clears the pending deactivation without calling the API', () => {
            component['onToggleActive'](gyms[0], false);

            component['cancelDeactivate']();

            expect(component['pendingDeactivation']()).toBeNull();
            httpMock.expectNone(`${ gymService.gymUrl }/1`);
        });

        it('isGymActiveDisplay() reflects the toggle back to active once the dialog is cancelled', () => {
            expect(component['isGymActiveDisplay'](gyms[0])).toBe(true);

            component['onToggleActive'](gyms[0], false);
            expect(component['isGymActiveDisplay'](gyms[0])).toBe(false);

            component['cancelDeactivate']();
            expect(component['isGymActiveDisplay'](gyms[0])).toBe(true);
        });

        it('isGymActiveDisplay() reflects the toggle back to active when the deactivation fails', () => {
            component['onToggleActive'](gyms[0], false);
            expect(component['isGymActiveDisplay'](gyms[0])).toBe(false);

            component['confirmDeactivate']();
            httpMock.expectOne(`${ gymService.gymUrl }/1`)
                .flush('error', { status: 500, statusText: 'Server error' });

            expect(component['isGymActiveDisplay'](gyms[0])).toBe(true);
        });

        it('confirmDeactivate() deactivates the gym but keeps it in the list, marked inactive', () => {
            const alertService = TestBed.inject(AlertService);
            component['onToggleActive'](gyms[0], false);

            component['confirmDeactivate']();

            expect(component['pendingDeactivation']()).toBeNull();
            const req = httpMock.expectOne(`${ gymService.gymUrl }/1`);
            expect(req.request.method).toBe('DELETE');
            req.flush(null);

            expect(component['gyms']()).toEqual([{ ...gyms[0], active: false }, gyms[1]]);
            expect(alertService.alert()?.severity).toBe('success');
        });

        it('shows an error alert and keeps the gym active when the deactivation fails', () => {
            const alertService = TestBed.inject(AlertService);
            component['onToggleActive'](gyms[0], false);

            component['confirmDeactivate']();

            httpMock.expectOne(`${ gymService.gymUrl }/1`)
                .flush('error', { status: 500, statusText: 'Server error' });

            expect(alertService.alert()?.severity).toBe('error');
            expect(component['gyms']()).toEqual(gyms);
        });
    });

    describe('reactivate', () => {
        beforeEach(() => {
            flushInitialLoad();
        });

        it('onToggleActive(gym, true) reactivates the gym right away without a confirmation', () => {
            const alertService = TestBed.inject(AlertService);
            component['onToggleActive'](gyms[1], true);

            const req = httpMock.expectOne(`${ gymService.gymUrl }/2/activate`);
            expect(req.request.method).toBe('PATCH');
            req.flush({ ...gyms[1], active: true });

            expect(component['pendingDeactivation']()).toBeNull();
            expect(component['gyms']()).toEqual([gyms[0], { ...gyms[1], active: true }]);
            expect(alertService.alert()?.severity).toBe('success');
        });

        it('isGymActiveDisplay() reflects the toggle back to inactive when the reactivation fails', () => {
            expect(component['isGymActiveDisplay'](gyms[1])).toBe(false);

            component['onToggleActive'](gyms[1], true);
            expect(component['isGymActiveDisplay'](gyms[1])).toBe(true);

            httpMock.expectOne(`${ gymService.gymUrl }/2/activate`)
                .flush('error', { status: 500, statusText: 'Server error' });

            expect(component['isGymActiveDisplay'](gyms[1])).toBe(false);
        });

        it('shows an error alert and keeps the gym inactive when the reactivation fails', () => {
            const alertService = TestBed.inject(AlertService);
            component['onToggleActive'](gyms[1], true);

            httpMock.expectOne(`${ gymService.gymUrl }/2/activate`)
                .flush('error', { status: 500, statusText: 'Server error' });

            expect(alertService.alert()?.severity).toBe('error');
            expect(component['gyms']()).toEqual(gyms);
        });
    });
});
