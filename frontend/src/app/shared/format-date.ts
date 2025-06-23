export class DateFormat {
  public static formatYYYYMMDD(dateInput: Date | string) {
    return new Date(dateInput).toISOString().slice(0, 10);
  }

  public static formatYYYYMMDDWithTime(dateInput: Date | string) {
    return new Date(dateInput).toISOString().slice(0, 16);
  }

  public static formatDate(dateInput: Date | string): string {
    const date = new Date(dateInput);
    const locale: string = 'de-at';
    const options: Intl.DateTimeFormatOptions = {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
    };

    return new Intl.DateTimeFormat(locale, options).format(date);
  }

  public static formatDateRange(
    dateInput1: Date | string,
    dateInput2: Date | string | null | undefined,
  ): string {
    const date1 = new Date(dateInput1);
    const date2 = new Date(dateInput2);

    if (date2 === null || date2 === undefined || date1.getTime() === date2.getTime()) {
      return DateFormat.formatDate(date1);
    }

    return `${DateFormat.formatDate(date1)} - ${DateFormat.formatDate(date2)}`;
  }

  public static formatDateTime(dateInput: Date | string): string {
    const date = new Date(dateInput);
    const locale: string = 'de-at';
    const options: Intl.DateTimeFormatOptions = {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    };

    return new Intl.DateTimeFormat(locale, options).format(date);
  }
}
