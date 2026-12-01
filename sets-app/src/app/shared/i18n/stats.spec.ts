import { statsI18n } from './stats';

describe('statsI18n.graphs.formatTotalWeight', () => {
    it('keeps kg for a value at or below 1000 kg', () => {
        expect(statsI18n.graphs.formatTotalWeight(1000)).toBe('1000 kg');
        expect(statsI18n.graphs.formatTotalWeight(600)).toBe('600 kg');
    });

    it('converts to tonnes with a decimal comma above 1000 kg', () => {
        expect(statsI18n.graphs.formatTotalWeight(1534)).toBe('1,5 t');
    });

    it('drops the decimal when the tonne value is a whole number', () => {
        expect(statsI18n.graphs.formatTotalWeight(2000)).toBe('2 t');
    });
});
