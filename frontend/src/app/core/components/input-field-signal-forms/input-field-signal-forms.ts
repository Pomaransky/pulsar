import { Component, computed, input } from '@angular/core';
import { FieldTree, FormField } from '@angular/forms/signals';
import { TranslateModule } from '@ngx-translate/core';
import { FloatLabelModule } from 'primeng/floatlabel';
import { IconFieldModule } from 'primeng/iconfield';
import { InputIconModule } from 'primeng/inputicon';
import { InputPasswordModule } from 'primeng/inputpassword';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { Textarea } from 'primeng/textarea';
import { SelectOption } from '../../models';

@Component({
  selector: 'app-input-field-signal-forms',
  imports: [
    InputTextModule,
    IconFieldModule,
    InputIconModule,
    TranslateModule,
    FloatLabelModule,
    InputPasswordModule,
    Textarea,
    SelectModule,
    FormField,
  ],
  styleUrl: './input-field-signal-forms.scss',
  templateUrl: './input-field-signal-forms.html',
})
export class InputFieldSignalForms {
  private static nextId = 0;

  readonly field = input.required<FieldTree<string | number | null>>();

  protected get textField(): FieldTree<string> {
    return this.field() as unknown as FieldTree<string>;
  }

  protected get selectField(): FieldTree<string | number | null> {
    return this.field() as unknown as FieldTree<string | number | null>;
  }

  // UI
  readonly id = input(`app-input-${++InputFieldSignalForms.nextId}`);
  readonly label = input<string>('');
  readonly icon = input<string>('');
  readonly floatLabelVariant = input<'in' | 'on'>('in');
  readonly placeholder = input<string | null>(null);
  readonly rows = input<number>(3);
  readonly options = input<SelectOption[]>([]);
  readonly type = input<'text' | 'password' | 'email' | 'textarea' | 'select'>('text');
  passwordMask = true;

  private readonly state = computed(() => this.field()());
  readonly showError = computed(() => (this.state().touched() || this.state().dirty()) && this.state().invalid());
  readonly firstError = computed(() => this.state().errors()[0]);

  togglePasswordMask(): void {
    this.passwordMask = !this.passwordMask;
  }
}
