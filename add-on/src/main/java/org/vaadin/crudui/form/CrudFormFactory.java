package org.vaadin.crudui.form;

import java.util.Objects;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import org.vaadin.crudui.CrudOperation;

public interface CrudFormFactory<B> {

	CrudForm<B> build(B bean);

	default CrudForm<B> build(B bean, CrudOperation operation) {
		return build(bean);
	}

	/**
	 * Configures Save or Cancel independently of the main CRUD action buttons.
	 * Custom factories retain their build and caption behavior in the returned factory.
	 */
	default FormButtonBuilder<? extends CrudFormFactory<B>> button(FormOperation operation) {
		Objects.requireNonNull(operation);
		CrudFormFactory<B> delegate = this;
		var configuredFactory = new CrudFormFactory<B>() {
			private final FormButtonBuilder<CrudFormFactory<B>> configuration = new FormButtonBuilder<>(this);

			@Override
			public FormButtonBuilder<? extends CrudFormFactory<B>> button(FormOperation action) {
				return action == operation ? configuration : CrudFormFactory.super.button(action);
			}

			@Override
			public CrudForm<B> build(B bean) {
				return delegate.build(bean);
			}

			@Override
			public CrudForm<B> build(B bean, CrudOperation action) {
				return delegate.build(bean, action);
			}

			@Override
			public String getCreateCaption() {
				return delegate.getCreateCaption();
			}

			@Override
			public String getUpdateCaption() {
				return delegate.getUpdateCaption();
			}

			@Override
			public void configureButton(Button button, FormOperation action) {
				delegate.configureButton(button, action);
				if (action == operation) {
					configuration.apply(button);
				}
			}
		};
		return configuredFactory.button(operation);
	}

	/**
	 * Applies form-action presentation when Crud shows a form.
	 */
	default void configureButton(Button button, FormOperation operation) {
		Objects.requireNonNull(operation);
		button.setText(operation == FormOperation.SAVE ? "Save" : "Cancel");
		button.setIcon(operation == FormOperation.SAVE ? VaadinIcon.CHECK.create() : null);
		button.removeThemeVariants(ButtonVariant.values());
		if (operation == FormOperation.SAVE) {
			button.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
		}
	}

	/**
	 * Gets the caption to use when creating a new bean.
	 * Default is "Add".
	 *
	 * @return The create caption
	 */
	default String getCreateCaption() {
		return "Add";
	}

	/**
	 * Gets the caption to use when updating an existing bean.
	 * Default is "Update".
	 *
	 * @return The update caption
	 */
	default String getUpdateCaption() {
		return "Update";
	}

}
