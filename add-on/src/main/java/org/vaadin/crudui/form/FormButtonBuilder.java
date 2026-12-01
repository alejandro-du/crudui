package org.vaadin.crudui.form;

import java.util.Objects;
import java.util.function.Supplier;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;

/**
 * Configures a form action and returns its factory to continue the fluent chain.
 *
 * @param <F> The form factory type
 */
public class FormButtonBuilder<F> {
	private final F factory;
	private String text;
	private boolean textConfigured;
	private Supplier<Component> iconSupplier;
	private boolean iconConfigured;
	private ButtonVariant[] variants;

	public FormButtonBuilder(F factory) {
		this.factory = Objects.requireNonNull(factory);
	}

	/**
	 * Sets the label, removing any icon and theme variants.
	 */
	public F label(String text) {
		return label(text, (Supplier<Component>) null);
	}

	/**
	 * Sets the label, icon supplier, and theme variants.
	 */
	public F label(String text, Supplier<Component> iconSupplier, ButtonVariant... variants) {
		this.text = text;
		textConfigured = true;
		icon(iconSupplier);
		variants(variants);
		return factory;
	}

	/**
	 * Sets the label, icon, and theme variants. Prefer a supplier for reused forms.
	 */
	public F label(String text, Component icon, ButtonVariant... variants) {
		return label(text, icon == null ? null : () -> icon, variants);
	}

	/**
	 * Sets only the icon, using a fresh component whenever the form is shown.
	 */
	public F icon(Supplier<Component> iconSupplier) {
		this.iconSupplier = iconSupplier;
		iconConfigured = true;
		return factory;
	}

	public F icon(Component icon) {
		return icon(() -> icon);
	}

	/**
	 * Replaces the theme variants without changing the label or icon.
	 */
	public F variants(ButtonVariant... variants) {
		this.variants = variants == null ? new ButtonVariant[0] : variants.clone();
		return factory;
	}

	/**
	 * Applies the configured properties, leaving other properties unchanged.
	 */
	public void apply(Button button) {
		if (textConfigured) {
			button.setText(text);
		}
		if (iconConfigured) {
			button.setIcon(iconSupplier == null ? null : iconSupplier.get());
		}
		if (variants != null) {
			button.removeThemeVariants(ButtonVariant.values());
			button.addThemeVariants(variants);
		}
	}
}
