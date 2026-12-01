import { TestBed } from '@angular/core/testing';
import { Title } from '@angular/platform-browser';
import { RouterStateSnapshot } from '@angular/router';
import { SetsTitleStrategy } from './sets-title-strategy';

describe('SetsTitleStrategy', () => {
    let strategy: SetsTitleStrategy;
    let title: Title;

    beforeEach(() => {
        TestBed.configureTestingModule({ providers: [Title] });
        title = TestBed.inject(Title);
        strategy = TestBed.runInInjectionContext(() => new SetsTitleStrategy());
    });

    it('suffixes the route title with the app name', () => {
        vi.spyOn(strategy, 'buildTitle').mockReturnValue('Bibliothèque');

        strategy.updateTitle({} as RouterStateSnapshot);

        expect(title.getTitle()).toBe('Bibliothèque · Sets');
    });

    it('falls back to the app name alone when the route has no title', () => {
        vi.spyOn(strategy, 'buildTitle').mockReturnValue(undefined);

        strategy.updateTitle({} as RouterStateSnapshot);

        expect(title.getTitle()).toBe('Sets');
    });
});
