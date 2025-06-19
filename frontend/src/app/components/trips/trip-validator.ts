export class TripValidator {
  public static readonly NAME_MIN_LENGTH: number = 3;
  public static readonly NAME_MAX_LENGTH: number = 100;

  private static readonly validationMessages = {
    name: {
      required: 'Name is required',
      minlength: `Name must be at least ${TripValidator.NAME_MIN_LENGTH} characters long`,
      maxlength: `Name cannot be more than ${TripValidator.NAME_MAX_LENGTH} characters long`,
    },
  };

  public static getErrorMessage(field: string, error: string): string {
    return TripValidator.validationMessages[field]?.[error] || 'Invalid value';
  }

  public static getDateErrorMessage(start: Date | null, end: Date | null): string | null {
    if (!start) {
      return "Start date is required";
    }

    if (!end) {
      end = start;
    }

    if (end < start) {
      return "End date cannot be before start date";
    }

    const startTrimmed = new Date(
      start.getFullYear(),
      start.getMonth(),
      start.getDate(),
    );
    const nowDate = new Date(Date.now());
    const nowTrimmed = new Date(nowDate.getFullYear(), nowDate.getMonth(), nowDate.getDate());

    if (startTrimmed < nowTrimmed) {
      return "Start date cannot be in the past";
    }

    return null;
  }
}
