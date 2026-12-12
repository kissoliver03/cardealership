package hu.mik.pte.prog5.carmanager.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import hu.mik.pte.prog5.carmanager.model.ServiceLog;
import hu.mik.pte.prog5.carmanager.service.ServiceLogService;
import hu.mik.pte.prog5.carmanager.views.layout.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;

@Route(value = "services", layout = MainLayout.class)
@RolesAllowed("ADMIN")
public class ServiceLogView extends VerticalLayout implements HasDynamicTitle {

    private final ServiceLogService serviceLogService;
    private final Grid<ServiceLog> grid = new Grid<>(ServiceLog.class, false);
    private final TextField searchField = new TextField();

    public ServiceLogView(ServiceLogService serviceLogService) {
        this.serviceLogService = serviceLogService;

        this.setSizeFull();
        this.setPadding(false);

        H3 viewTitle = new H3(getTranslation("service.list.title"));

        this.searchField.setPlaceholder(getTranslation("service.filter.searchPlaceholder"));
        this.searchField.setClearButtonVisible(true);
        this.searchField.setValueChangeMode(ValueChangeMode.LAZY);
        this.searchField.addValueChangeListener(e -> this.applyFilters());

        Button resetButton = new Button(getTranslation("filter.reset"), e -> this.resetFilters());

        HorizontalLayout filterBar = new HorizontalLayout(this.searchField, resetButton);
        filterBar.setWidthFull();
        filterBar.setAlignItems(Alignment.CENTER);
        filterBar.expand(this.searchField);

        this.grid.addColumn(log -> log.getCar().getCarManufacturer() + " " +
                log.getCar().getCarModel() + " (" + log.getCar().getLicensePlate() + ")")
                .setHeader(getTranslation("rental.car"))
                .setAutoWidth(true);

        this.grid.addColumn(ServiceLog::getFromDate)
                .setHeader(getTranslation("service.form.fromDate"))
                .setAutoWidth(true);

        this.grid.addColumn(ServiceLog::getToDate)
                .setHeader(getTranslation("service.form.toDate"))
                .setAutoWidth(true);

        this.grid.addColumn(ServiceLog::getServiceDescription)
                .setHeader(getTranslation("service.form.description"))
                .setAutoWidth(true);

        this.grid.addColumn(log -> log.getServiceFee() != null ?
                String.format("%,.0f %s", log.getServiceFee(), getTranslation("app.currency")) : "-")
                .setHeader(getTranslation("service.form.fee"))
                .setAutoWidth(true);

        this.grid.setEmptyStateText(getTranslation("service.list.empty"));

        this.add(viewTitle, filterBar, this.grid);
        this.applyFilters();
    }

    private void applyFilters() {
        String query = this.searchField.getValue() != null ? this.searchField.getValue().trim().toLowerCase() : "";

        List<ServiceLog> filtered = this.serviceLogService.listAll().stream()
                .filter(log -> query.isEmpty() ||
                        (log.getServiceDescription() != null && log.getServiceDescription().toLowerCase().contains(query)) ||
                        (log.getCar() != null && (
                                (log.getCar().getLicensePlate() != null && log.getCar().getLicensePlate().toLowerCase().contains(query)) ||
                                (log.getCar().getCarManufacturer() != null && log.getCar().getCarManufacturer().toLowerCase().contains(query)) ||
                                (log.getCar().getCarModel() != null && log.getCar().getCarModel().toLowerCase().contains(query))
                        )))
                .toList();

        this.grid.setItems(filtered);
    }

    private void resetFilters() {
        this.searchField.clear();
        this.applyFilters();
    }

    @Override
    public String getPageTitle() {
        return getTranslation("service.list.title") + " | Car Manager";
    }
}
