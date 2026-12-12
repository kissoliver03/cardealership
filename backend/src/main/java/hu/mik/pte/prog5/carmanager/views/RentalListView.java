package hu.mik.pte.prog5.carmanager.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import hu.mik.pte.prog5.carmanager.model.Rental;
import hu.mik.pte.prog5.carmanager.model.Reserve;
import hu.mik.pte.prog5.carmanager.service.RentalService;
import hu.mik.pte.prog5.carmanager.service.ReserveService;
import hu.mik.pte.prog5.carmanager.views.layout.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Route(value = "rentals", layout = MainLayout.class)
@RolesAllowed("ADMIN")
public class RentalListView extends VerticalLayout implements HasDynamicTitle {

    private final RentalService rentalService;
    private final ReserveService reserveService;

    private final Grid<Reserve> reserveGrid = new Grid<>(Reserve.class, false);
    private final Grid<Rental> grid = new Grid<>(Rental.class, false);

    private final TextField searchField = new TextField();
    private final Select<String> statusFilter = new Select<>();

    public RentalListView(RentalService rentalService, ReserveService reserveService) {
        this.rentalService = rentalService;
        this.reserveService = reserveService;

        this.setSizeFull();
        this.setPadding(false);

        H3 viewTitle = new H3(getTranslation("rental.list.title"));

        HorizontalLayout topBar = new HorizontalLayout(viewTitle);
        topBar.setWidthFull();
        topBar.setAlignItems(Alignment.CENTER);

        this.searchField.setPlaceholder(getTranslation("rental.filter.searchPlaceholder"));
        this.searchField.setClearButtonVisible(true);
        this.searchField.setValueChangeMode(ValueChangeMode.LAZY);
        this.searchField.addValueChangeListener(e -> this.applyFilters());

        this.statusFilter.setPlaceholder(getTranslation("rental.filter.allStatus"));
        this.statusFilter.setEmptySelectionAllowed(true);
        this.statusFilter.setEmptySelectionCaption(getTranslation("rental.filter.allStatus"));
        this.statusFilter.setItems("ACTIVE", "CLOSED");
        this.statusFilter.setItemLabelGenerator(s -> {
            if ("ACTIVE".equals(s)) {
                return getTranslation("rental.status.active");
            } else if ("CLOSED".equals(s)) {
                return getTranslation("rental.status.closed");
            }
            return getTranslation("rental.filter.allStatus");
        });
        this.statusFilter.setWidth("180px");
        this.statusFilter.addValueChangeListener(e -> this.applyFilters());

        Button resetButton = new Button(getTranslation("filter.reset"), e -> this.resetFilters());

        HorizontalLayout filterBar = new HorizontalLayout(this.searchField, this.statusFilter, resetButton);
        filterBar.setWidthFull();
        filterBar.setAlignItems(Alignment.CENTER);
        filterBar.expand(this.searchField);

        H4 reservesHeading = new H4(getTranslation("rental.admin.reservesTitle"));

        this.reserveGrid.setWidthFull();
        this.reserveGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_COMPACT);

        this.reserveGrid.addColumn(reserve -> {
            String name = reserve.getCustomer().getFullName();
            if (Boolean.TRUE.equals(reserve.getCustomer().getIsRegularCustomer())) {
                name += " (VIP)";
            }
            return name;
        }).setHeader(getTranslation("rental.customer")).setFlexGrow(2);

        this.reserveGrid.addColumn(reserve -> reserve.getCar().getCarManufacturer() + " " +
                reserve.getCar().getCarModel() + " (" + reserve.getCar().getLicensePlate() + ")")
                .setHeader(getTranslation("rental.car")).setFlexGrow(3);

        this.reserveGrid.addColumn(Reserve::getFromDate)
                .setHeader(getTranslation("rental.fromDate")).setWidth("120px").setFlexGrow(0);

        this.reserveGrid.addColumn(Reserve::getToDate)
                .setHeader(getTranslation("rental.toDate")).setWidth("195px").setFlexGrow(0);

        this.reserveGrid.addColumn(this::formatReserveEstimatedFee)
                .setHeader(getTranslation("user.reservations.estimatedFee")).setWidth("125px").setFlexGrow(0);

        this.reserveGrid.addComponentColumn(this::createReserveStatusBadge)
                .setHeader(getTranslation("rental.status")).setWidth("110px").setFlexGrow(0);

        this.reserveGrid.addComponentColumn(this::createReserveActions)
                .setHeader(getTranslation("rental.actions")).setWidth("145px").setFlexGrow(0);

        this.reserveGrid.setEmptyStateText(getTranslation("rental.admin.reservesEmpty"));
        this.reserveGrid.setAllRowsVisible(true);

        H4 rentalsHeading = new H4(getTranslation("rental.admin.rentalsTitle"));

        this.grid.setWidthFull();
        this.grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_COMPACT);

        this.grid.addColumn(rental -> {
            String name = rental.getCustomer().getFullName();
            if (Boolean.TRUE.equals(rental.getCustomer().getIsRegularCustomer())) {
                name += " (VIP)";
            }
            return name;
        }).setHeader(getTranslation("rental.customer")).setFlexGrow(2);

        this.grid.addColumn(rental -> rental.getCar().getCarManufacturer() + " " +
                rental.getCar().getCarModel() + " (" + rental.getCar().getLicensePlate() + ")")
                .setHeader(getTranslation("rental.car")).setFlexGrow(3);

        this.grid.addColumn(Rental::getFromDate)
                .setHeader(getTranslation("rental.fromDate")).setWidth("115px").setFlexGrow(0);

        this.grid.addColumn(Rental::getToDate)
                .setHeader(getTranslation("rental.toDate")).setWidth("195px").setFlexGrow(0);

        this.grid.addColumn(rental -> rental.getReturnDate() != null ? rental.getReturnDate().toString() : "-")
                .setHeader(getTranslation("rental.returnDate")).setWidth("195px").setFlexGrow(0);

        this.grid.addColumn(rental -> rental.getRentalFee() != null ?
                String.format("%,.0f %s", rental.getRentalFee(), getTranslation("app.currency")) : "-")
                .setHeader(getTranslation("rental.fee")).setWidth("115px").setFlexGrow(0);

        this.grid.addComponentColumn(this::createStatusBadge)
                .setHeader(getTranslation("rental.status")).setWidth("100px").setFlexGrow(0);

        this.grid.addComponentColumn(this::createActions)
                .setHeader(getTranslation("rental.actions")).setWidth("130px").setFlexGrow(0);

        this.grid.setEmptyStateText(getTranslation("rental.empty"));
        this.grid.setAllRowsVisible(true);

        this.add(topBar, filterBar, reservesHeading, this.reserveGrid, rentalsHeading, this.grid);
        this.applyFilters();
    }

    private String formatReserveEstimatedFee(Reserve reserve) {
        BigDecimal fee = this.rentalService.calculateEstimatedFee(
                reserve.getCar().getCarId(),
                reserve.getCustomer().getCustomerId(),
                reserve.getFromDate(),
                reserve.getToDate()
        );
        return String.format("%,.0f %s", fee, getTranslation("app.currency"));
    }

    private Span createReserveStatusBadge(Reserve reserve) {
        Span badge = new Span(getTranslation("status.RESERVED"));
        badge.getElement().getThemeList().add("badge contrast");
        return badge;
    }

    private HorizontalLayout createReserveActions(Reserve reserve) {
        Button cancelButton = new Button(getTranslation("user.reservations.cancel"), e -> {
            ConfirmDialog dialog = new ConfirmDialog();
            dialog.setHeader(getTranslation("user.reservations.cancel.header"));
            dialog.setText(getTranslation("user.reservations.cancel.confirm", reserve.getCar().getLicensePlate()));

            dialog.setCancelable(true);
            dialog.setCancelText(getTranslation("car.cancel"));
            dialog.setConfirmText(getTranslation("user.reservations.cancel"));
            dialog.setConfirmButtonTheme("error primary");

            dialog.addConfirmListener(ev -> {
                this.reserveService.cancelReservationByAdmin(reserve.getReserveId());
                this.applyFilters();
            });

            dialog.open();
        });
        cancelButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
        return new HorizontalLayout(cancelButton);
    }

    private Span createStatusBadge(Rental rental) {
        Span badge;
        if (rental.getReturnDate() == null) {
            badge = new Span(getTranslation("rental.status.active"));
            badge.getElement().getThemeList().add("badge primary");
        } else {
            badge = new Span(getTranslation("rental.status.closed"));
            badge.getElement().getThemeList().add("badge success");
        }
        return badge;
    }

    private HorizontalLayout createActions(Rental rental) {
        if (rental.getReturnDate() != null) {
            return new HorizontalLayout();
        }

        Button returnButton = new Button(getTranslation("rental.returnButton"), e -> {
            ConfirmDialog dialog = new ConfirmDialog();
            dialog.setHeader(getTranslation("rental.return.dialog.header"));
            dialog.setText(getTranslation("rental.return.dialog.text", rental.getCar().getLicensePlate()));

            dialog.setCancelable(true);
            dialog.setCancelText(getTranslation("car.cancel"));
            dialog.setConfirmText(getTranslation("rental.return.dialog.confirm"));
            dialog.setConfirmButtonTheme("primary");

            dialog.addConfirmListener(ev -> {
                this.rentalService.returnCar(rental.getCar().getCarId(), LocalDate.now());
                this.applyFilters();
            });

            dialog.open();
        });
        returnButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);

        return new HorizontalLayout(returnButton);
    }

    private void applyFilters() {
        String query = this.searchField.getValue() != null ? this.searchField.getValue().trim().toLowerCase() : "";
        String status = this.statusFilter.getValue();

        List<Reserve> filteredReserves = this.reserveService.listAll().stream()
                .filter(r -> query.isEmpty() ||
                        (r.getCustomer() != null && r.getCustomer().getFullName().toLowerCase().contains(query)) ||
                        (r.getCar() != null && (
                                (r.getCar().getLicensePlate() != null && r.getCar().getLicensePlate().toLowerCase().contains(query)) ||
                                (r.getCar().getCarManufacturer() != null && r.getCar().getCarManufacturer().toLowerCase().contains(query)) ||
                                (r.getCar().getCarModel() != null && r.getCar().getCarModel().toLowerCase().contains(query))
                        )))
                .toList();
        this.reserveGrid.setItems(filteredReserves);

        List<Rental> filteredRentals = this.rentalService.list().stream()
                .filter(r -> query.isEmpty() ||
                        (r.getCustomer() != null && r.getCustomer().getFullName().toLowerCase().contains(query)) ||
                        (r.getCar() != null && (
                                (r.getCar().getLicensePlate() != null && r.getCar().getLicensePlate().toLowerCase().contains(query)) ||
                                (r.getCar().getCarManufacturer() != null && r.getCar().getCarManufacturer().toLowerCase().contains(query)) ||
                                (r.getCar().getCarModel() != null && r.getCar().getCarModel().toLowerCase().contains(query))
                        )))
                .filter(r -> {
                    if ("ACTIVE".equals(status)) {
                        return r.getReturnDate() == null;
                    } else if ("CLOSED".equals(status)) {
                        return r.getReturnDate() != null;
                    }
                    return true;
                })
                .toList();

        this.grid.setItems(filteredRentals);
    }

    private void resetFilters() {
        this.searchField.clear();
        this.statusFilter.clear();
        this.applyFilters();
    }

    @Override
    public String getPageTitle() {
        return getTranslation("rental.list.title") + " | Car Manager";
    }
}
