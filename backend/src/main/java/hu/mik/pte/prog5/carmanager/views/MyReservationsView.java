package hu.mik.pte.prog5.carmanager.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import hu.mik.pte.prog5.carmanager.model.AppUser;
import hu.mik.pte.prog5.carmanager.model.Customer;
import hu.mik.pte.prog5.carmanager.model.Rental;
import hu.mik.pte.prog5.carmanager.model.Reserve;
import hu.mik.pte.prog5.carmanager.service.CustomUserDetailsService;
import hu.mik.pte.prog5.carmanager.service.RentalService;
import hu.mik.pte.prog5.carmanager.service.ReserveService;
import hu.mik.pte.prog5.carmanager.views.layout.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.math.BigDecimal;
import java.util.List;

@Route(value = "my-reservations", layout = MainLayout.class)
@RolesAllowed("USER")
public class MyReservationsView extends VerticalLayout implements HasDynamicTitle {

    private final ReserveService reserveService;
    private final RentalService rentalService;
    private final CustomUserDetailsService userDetailsService;
    private final AuthenticationContext authenticationContext;

    private final Grid<Reserve> reserveGrid = new Grid<>(Reserve.class, false);
    private final Grid<Rental> rentalGrid = new Grid<>(Rental.class, false);

    public MyReservationsView(ReserveService reserveService,
                              RentalService rentalService,
                              CustomUserDetailsService userDetailsService,
                              AuthenticationContext authenticationContext) {
        this.reserveService = reserveService;
        this.rentalService = rentalService;
        this.userDetailsService = userDetailsService;
        this.authenticationContext = authenticationContext;

        this.setSizeFull();
        this.setPadding(false);

        H3 pageTitle = new H3(getTranslation("user.reservations.title"));
        H4 reservesHeading = new H4(getTranslation("user.reservations.upcoming"));
        H4 rentalsHeading = new H4(getTranslation("user.reservations.rentals"));

        this.reserveGrid.addColumn(r -> r.getCar().getCarManufacturer() + " " + r.getCar().getCarModel() + " (" + r.getCar().getLicensePlate() + ")")
                .setHeader(getTranslation("rental.car"))
                .setAutoWidth(true);

        this.reserveGrid.addColumn(Reserve::getFromDate)
                .setHeader(getTranslation("rental.fromDate"))
                .setAutoWidth(true);

        this.reserveGrid.addColumn(Reserve::getToDate)
                .setHeader(getTranslation("rental.toDate"))
                .setAutoWidth(true);

        this.reserveGrid.addColumn(this::formatEstimatedFee)
                .setHeader(getTranslation("user.reservations.estimatedFee"))
                .setAutoWidth(true);

        this.reserveGrid.addComponentColumn(this::createReserveActions)
                .setHeader(getTranslation("car.actions"))
                .setAutoWidth(true);

        this.reserveGrid.setEmptyStateText(getTranslation("user.reservations.empty"));
        this.reserveGrid.setAllRowsVisible(true);

        this.rentalGrid.addColumn(r -> r.getCar().getCarManufacturer() + " " + r.getCar().getCarModel() + " (" + r.getCar().getLicensePlate() + ")")
                .setHeader(getTranslation("rental.car"))
                .setAutoWidth(true);

        this.rentalGrid.addColumn(Rental::getFromDate)
                .setHeader(getTranslation("rental.fromDate"))
                .setAutoWidth(true);

        this.rentalGrid.addColumn(Rental::getToDate)
                .setHeader(getTranslation("rental.toDate"))
                .setAutoWidth(true);

        this.rentalGrid.addColumn(r -> r.getReturnDate() != null ? r.getReturnDate().toString() : "-")
                .setHeader(getTranslation("rental.returnDate"))
                .setAutoWidth(true);

        this.rentalGrid.addColumn(r -> r.getRentalFee() != null ?
                        String.format("%,.0f %s", r.getRentalFee(), getTranslation("app.currency")) : "-")
                .setHeader(getTranslation("rental.fee"))
                .setAutoWidth(true);

        this.rentalGrid.addComponentColumn(this::createRentalStatusBadge)
                .setHeader(getTranslation("rental.status"))
                .setAutoWidth(true);

        this.rentalGrid.setEmptyStateText(getTranslation("user.reservations.rentalsEmpty"));
        this.rentalGrid.setAllRowsVisible(true);

        this.add(pageTitle, reservesHeading, this.reserveGrid, rentalsHeading, this.rentalGrid);
        this.refresh();
    }

    private String formatEstimatedFee(Reserve reserve) {
        BigDecimal fee = this.rentalService.calculateEstimatedFee(
                reserve.getCar().getCarId(),
                reserve.getCustomer().getCustomerId(),
                reserve.getFromDate(),
                reserve.getToDate()
        );
        return String.format("%,.0f %s", fee, getTranslation("app.currency"));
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
                Customer customer = this.getCurrentCustomer();
                if (customer != null) {
                    this.reserveService.cancelReservation(reserve.getReserveId(), customer.getCustomerId());
                    Notification.show(getTranslation("user.reservations.cancelled"));
                    this.refresh();
                }
            });
            dialog.open();
        });
        cancelButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
        return new HorizontalLayout(cancelButton);
    }

    private Span createRentalStatusBadge(Rental rental) {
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

    private Customer getCurrentCustomer() {
        String username = this.authenticationContext.getPrincipalName().orElse(null);
        if (username == null) {
            return null;
        }
        AppUser appUser = this.userDetailsService.findByUsername(username);
        return appUser != null ? appUser.getCustomer() : null;
    }

    private void refresh() {
        Customer customer = this.getCurrentCustomer();
        if (customer == null) {
            this.reserveGrid.setItems(List.of());
            this.rentalGrid.setItems(List.of());
            return;
        }
        this.reserveGrid.setItems(this.reserveService.listByCustomer(customer.getCustomerId()));
        this.rentalGrid.setItems(this.rentalService.getCustomerHistory(customer.getCustomerId()));
    }

    @Override
    public String getPageTitle() {
        return getTranslation("user.reservations.title") + " | Car Manager";
    }
}
