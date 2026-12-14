package de.symeda.sormas.ui.samples;

import com.vaadin.navigator.ViewChangeListener;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.VerticalLayout;

import de.symeda.sormas.api.utils.criteria.BaseCriteria;
import de.symeda.sormas.ui.utils.ReloadableGrid;

public abstract class AbstractSampleGridComponent<T, C extends BaseCriteria> extends VerticalLayout {

	private static final long serialVersionUID = 2805771019861077651L;

	public abstract ReloadableGrid<T, C> getGrid();

	public abstract MenuBar getBulkOperationsDropdown();

	public abstract C getCriteria();

	public void reload(ViewChangeListener.ViewChangeEvent event) {
		String params = event.getParameters().trim();
		if (params.startsWith("?")) {
			params = params.substring(1);
			getCriteria().fromUrlParams(params);
		}
		updateFilterComponents();
		getGrid().reload();
	}

	public abstract void updateFilterComponents();
}
