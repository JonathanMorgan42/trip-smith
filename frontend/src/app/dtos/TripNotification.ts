export interface TripNotification {
  type: TripNotificationType;
  target: TripNotificationTarget;
}

export enum TripNotificationType {
  CREATE = 'CREATE',
  UPDATE = 'UPDATE',
  LOCK = 'LOCK',
  UNLOCK = 'UNLOCK',
  DELETE = 'DELETE',
}

export enum TripNotificationTarget {
  TRIP = 'TRIP',
  LOCATION = 'LOCATION',
  DOCUMENT = 'DOCUMENT',
  TRANSPORT = 'TRANSPORT',
  NOTE = 'NOTE',
  USERS = 'USERS',
}
