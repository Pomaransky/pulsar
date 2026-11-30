import {
  Component,
  DestroyRef,
  inject,
  signal,
} from '@angular/core';
import { ButtonModule } from 'primeng/button';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { finalize } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { form, required } from '@angular/forms/signals';
import { Dialog } from '../../../../components';
import { InputFieldSignalForms } from '../../../../components/input-field-signal-forms/input-field-signal-forms';
import { User, UserBanType, SelectOption } from '../../../../models';
import { UserApiService } from '../../../../services/user-api-service';
import { UsersStore } from '../../../../store/users.store';
import {
  BAN_DURATION_PRESETS,
  BAN_TYPE_OPTIONS,
} from '../../constants/ban-options.const';
import { SelectModule } from 'primeng/select';

interface BanForm {
  banType: UserBanType;
  durationMinutes: number;
}

const initialFormModel: BanForm = {
  banType: UserBanType.PERM,
  durationMinutes: 5,
};

@Component({
  selector: 'app-apply-ban-dialog',
  imports: [
    Dialog,
    ButtonModule,
    TranslateModule,
    InputFieldSignalForms,
    SelectModule
  ],
  templateUrl: './apply-ban-dialog.html',
  styleUrl: './apply-ban-dialog.scss',
})
export class ApplyBanDialog {
  private userApiService = inject(UserApiService);
  private usersStore = inject(UsersStore);
  private destroyRef = inject(DestroyRef);
  private translate = inject(TranslateService);

  visible = signal(false);
  selectedUser = signal<User | null>(null);
  banTypeOptions: SelectOption<UserBanType>[] = [];
  durationOptions: SelectOption<number>[] = [];

  banFormModel = signal<BanForm>({ ...initialFormModel });

  banForm = form(this.banFormModel, (fieldPath) => {
    required(fieldPath.banType, { message: '' });
    required(fieldPath.durationMinutes, { message: '' });
  });

  readonly UserBanType = UserBanType;

  showDialog(user: User): void {
    this.selectedUser.set(user);
    this.banTypeOptions = BAN_TYPE_OPTIONS.map((option) => ({
      value: option.value,
      label: this.translate.instant(option.label),
    }));
    this.durationOptions = BAN_DURATION_PRESETS.map((option) => ({
      value: option.minutes,
      label: this.translate.instant(option.label),
    }));

    this.banForm().reset({ ...initialFormModel });
    this.visible.set(true);
  }

  onApply(event: Event): void {
    event.preventDefault();
    console.log(this.banFormModel())

    if (this.banForm().invalid()) {
      return;
    }

    const user = this.selectedUser();
    if (!user) {
      return;
    }

    const { banType, durationMinutes } = this.banFormModel();

    const payload = {
      banType,
      ...(banType === UserBanType.TIME
        ? {
          banExpiresAt: new Date(
            Date.now() + durationMinutes * 60 * 1000,
          ).toISOString(),
        }
        : { banExpiresAt: null }),
    };

    this.userApiService
      .updateUserBan(user.id.toString(), payload)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.visible.set(false)),
      )
      .subscribe(() => this.usersStore.reload());
  }

  changeVisibility(isVisible: boolean): void {
    this.visible.set(isVisible);

    if (!isVisible) {
      this.banForm().reset(initialFormModel);
    }
  }
}