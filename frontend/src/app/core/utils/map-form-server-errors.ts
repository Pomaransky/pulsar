import { HttpErrorResponse } from '@angular/common/http';
import { FieldTree, ValidationError } from '@angular/forms/signals';

export function mapFormServerErrors<T extends Record<string, any>>(
  form: FieldTree<T>,
  err: unknown,
  fallbackMessageKey = 'common.unexpectedError.unexpected'
): ValidationError.WithOptionalFieldTree[] {
  if (err instanceof HttpErrorResponse) {
    const errorsMap = err.error?.errors;

    if (errorsMap && typeof errorsMap === 'object') {
      const fieldErrors = Object.entries(errorsMap)
        .map(([fieldName, message]) => {
          const targetField = (form as Record<string, any>)[fieldName];
          return targetField
            ? {
                fieldTree: targetField,
                kind: 'server',
                message: String(message),
              }
            : null;
        })
        .filter((item): item is NonNullable<typeof item> => item !== null);

      if (fieldErrors.length > 0) {
        return fieldErrors;
      }
    }

    if (err.error?.detail) {
      return [
        {
          fieldTree: form,
          kind: 'server',
          message: String(err.error.detail),
        },
      ];
    }
  }

  return [
    {
      fieldTree: form,
      kind: 'server',
      message: err instanceof Error && err.message ? err.message : fallbackMessageKey,
    },
  ];
}