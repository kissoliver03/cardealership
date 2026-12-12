package hu.mik.pte.prog5.carmanager.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import hu.mik.pte.prog5.carmanager.model.AppUser;
import hu.mik.pte.prog5.carmanager.model.Car;
import hu.mik.pte.prog5.carmanager.model.Category;
import hu.mik.pte.prog5.carmanager.model.Customer;
import hu.mik.pte.prog5.carmanager.service.CarService;
import hu.mik.pte.prog5.carmanager.service.CategoryService;
import hu.mik.pte.prog5.carmanager.service.CustomUserDetailsService;
import hu.mik.pte.prog5.carmanager.service.RentalService;
import hu.mik.pte.prog5.carmanager.service.ReserveService;
import hu.mik.pte.prog5.carmanager.views.layout.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Route(value = "browse", layout = MainLayout.class)
@RolesAllowed("USER")
public class UserCatalogView extends VerticalLayout implements HasDynamicTitle {

    private final CarService carService;
    private final CategoryService categoryService;
    private final RentalService rentalService;
    private final ReserveService reserveService;
    private final CustomUserDetailsService userDetailsService;
    private final AuthenticationContext authenticationContext;

    private final Grid<Car> grid = new Grid<>(Car.class, false);
    private final TextField searchField = new TextField();
    private final Select<Category> categoryFilter = new Select<>();

    public UserCatalogView(CarService carService,
                           CategoryService categoryService,
                           RentalService rentalService,
                           ReserveService reserveService,
                           CustomUserDetailsService userDetailsService,
                           AuthenticationContext authenticationContext) {
        this.carService = carService;
        this.categoryService = categoryService;
        this.rentalService = rentalService;
        this.reserveService = reserveService;
        this.userDetailsService = userDetailsService;
        this.authenticationContext = authenticationContext;

        this.setSizeFull();
        this.setPadding(false);

        H3 viewTitle = new H3(getTranslation("user.catalog.title"));

        this.searchField.setPlaceholder(getTranslation("car.filter.searchPlaceholder"));
        this.searchField.setClearButtonVisible(true);
        this.searchField.setValueChangeMode(ValueChangeMode.LAZY);
        this.searchField.addValueChangeListener(e -> this.applyFilters());

        this.categoryFilter.setPlaceholder(getTranslation("car.filter.allCategories"));
        this.categoryFilter.setEmptySelectionAllowed(true);
        this.categoryFilter.setEmptySelectionCaption(getTranslation("car.filter.allCategories"));
        this.categoryFilter.setItems(this.categoryService.list());
        this.categoryFilter.setItemLabelGenerator(cat -> cat != null ? this.formatCategoryName(cat.getCategoryName()) : getTranslation("car.filter.allCategories"));
        this.categoryFilter.setWidth("200px");
        this.categoryFilter.addValueChangeListener(e -> this.applyFilters());

        Button resetButton = new Button(getTranslation("filter.reset"), e -> this.resetFilters());

        HorizontalLayout filterBar = new HorizontalLayout(this.searchField, this.categoryFilter, resetButton);
        filterBar.setWidthFull();
        filterBar.setAlignItems(Alignment.CENTER);
        filterBar.expand(this.searchField);

        this.grid.addColumn(Car::getLicensePlate)
                .setHeader(getTranslation("car.licensePlate"))
                .setAutoWidth(true);

        this.grid.addColumn(car -> car.getCarManufacturer() + " " + car.getCarModel())
                .setHeader(getTranslation("car.makeModel"))
                .setAutoWidth(true);

        this.grid.addColumn(car -> this.formatCategoryName(car.getCategoryName()))
                .setHeader(getTranslation("car.category"))
                .setAutoWidth(true);

        this.grid.addColumn(car -> car.getDailyFee() != null ? car.getDailyFee() + " " + getTranslation("app.dailyFeeUnit") : "-")
                .setHeader(getTranslation("car.dailyFee"))
                .setAutoWidth(true);

        this.grid.addColumn(car -> String.format("%,d km", car.getMileage()))
                .setHeader(getTranslation("car.mileage"))
                .setAutoWidth(true);

        this.grid.addComponentColumn(this::createActions)
                .setHeader(getTranslation("car.actions"))
                .setAutoWidth(true);

        this.grid.setEmptyStateText(getTranslation("user.catalog.empty"));

        this.add(viewTitle, filterBar, this.grid);
        this.applyFilters();
    }

    private HorizontalLayout createActions(Car car) {
        Button detailsButton = new Button(getTranslation("user.catalog.details"), e -> this.openDetailsDialog(car));
        detailsButton.addThemeVariants(ButtonVariant.LUMO_SMALL);

        Button bookButton = new Button(getTranslation("user.catalog.book"), e -> this.openBookingDialog(car));
        bookButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);

        return new HorizontalLayout(detailsButton, bookButton);
    }

    private void openDetailsDialog(Car car) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(car.getCarManufacturer() + " " + car.getCarModel());
        dialog.setWidth("420px");

        FormLayout layout = new FormLayout();
        layout.addFormItem(new Span(car.getLicensePlate()), getTranslation("car.licensePlate"));
        layout.addFormItem(new Span(car.getCarManufacturer()), getTranslation("car.form.make"));
        layout.addFormItem(new Span(car.getCarModel()), getTranslation("car.form.model"));
        layout.addFormItem(new Span(this.formatCategoryName(car.getCategoryName())), getTranslation("car.category"));
        layout.addFormItem(new Span(car.getDailyFee() + " " + getTranslation("app.dailyFeeUnit")), getTranslation("car.dailyFee"));
        layout.addFormItem(new Span(String.format("%,d km", car.getMileage())), getTranslation("car.mileage"));
        layout.addFormItem(new Span(getTranslation("status." + car.getStatus().name())), getTranslation("car.status"));

        dialog.add(layout);

        Button closeButton = new Button(getTranslation("user.dialog.close"), e -> dialog.close());
        Button bookButton = new Button(getTranslation("user.catalog.book"), e -> {
            dialog.close();
            this.openBookingDialog(car);
        });
        bookButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        dialog.getFooter().add(closeButton, bookButton);
        dialog.open();
    }

    private void openBookingDialog(Car car) {
        Customer customer = this.getCurrentCustomer();
        if (customer == null) {
            Notification.show(getTranslation("user.booking.noCustomer"));
            return;
        }

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(getTranslation("user.booking.title", car.getCarManufacturer() + " " + car.getCarModel()));
        dialog.setWidth("460px");

        Span carInfo = new Span(car.getLicensePlate() + " | " + this.formatCategoryName(car.getCategoryName()) + " | " + car.getDailyFee() + " " + getTranslation("app.dailyFeeUnit"));
        carInfo.getStyle().set("font-weight", "500");

        LocalDate today = LocalDate.now();
        DatePicker fromDatePicker = new DatePicker(getTranslation("user.booking.fromDate"));
        fromDatePicker.setMin(today);
        fromDatePicker.setValue(today);
        fromDatePicker.setWidthFull();

        DatePicker toDatePicker = new DatePicker(getTranslation("user.booking.toDate"));
        toDatePicker.setMin(today);
        toDatePicker.setValue(today.plusDays(1));
        toDatePicker.setWidthFull();

        Span availabilitySpan = new Span();
        Span bookingTypeSpan = new Span();
        Span estimatedFeeSpan = new Span();
        estimatedFeeSpan.getStyle().set("font-weight", "600");

        Button confirmButton = new Button(getTranslation("user.booking.submit"));
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Runnable updateEstimate = () -> {
            LocalDate from = fromDatePicker.getValue();
            LocalDate to = toDatePicker.getValue();

            if (from == null || to == null) {
                availabilitySpan.setText("");
                bookingTypeSpan.setText("");
                estimatedFeeSpan.setText("");
                confirmButton.setEnabled(false);
                return;
            }

            if (from.isAfter(to)) {
                availabilitySpan.setText(getTranslation("user.booking.invalidDates"));
                availabilitySpan.getStyle().set("color", "var(--lumo-error-text-color)");
                bookingTypeSpan.setText("");
                estimatedFeeSpan.setText("");
                confirmButton.setEnabled(false);
                return;
            }

            boolean available = this.reserveService.isCarAvailableForPeriod(car.getCarId(), from, to);
            if (available) {
                availabilitySpan.setText(getTranslation("user.booking.available"));
                availabilitySpan.getStyle().set("color", "var(--lumo-success-text-color)");
                confirmButton.setEnabled(true);
            } else {
                availabilitySpan.setText(getTranslation("user.booking.unavailable"));
                availabilitySpan.getStyle().set("color", "var(--lumo-error-text-color)");
                confirmButton.setEnabled(false);
            }

            if (from.isAfter(today)) {
                bookingTypeSpan.setText(getTranslation("user.booking.type.future"));
            } else {
                bookingTypeSpan.setText(getTranslation("user.booking.type.immediate"));
            }

            BigDecimal estimated = this.rentalService.calculateEstimatedFee(car.getCarId(), customer.getCustomerId(), from, to);
            long days = Math.max(1, ChronoUnit.DAYS.between(from, to));
            String feeText = getTranslation("user.booking.estimatedFee",
                    String.format("%,.0f", estimated),
                    getTranslation("app.currency"),
                    days);
            if (Boolean.TRUE.equals(customer.getIsRegularCustomer())) {
                feeText += " (" + getTranslation("user.booking.vipDiscount") + ")";
            }
            estimatedFeeSpan.setText(feeText);
        };

        fromDatePicker.addValueChangeListener(e -> {
            LocalDate newFrom = e.getValue();
            if (newFrom != null) {
                if (newFrom.isBefore(today)) {
                    fromDatePicker.setValue(today);
                    return;
                }
                if (toDatePicker.getValue() != null && toDatePicker.getValue().isBefore(newFrom)) {
                    toDatePicker.setValue(newFrom);
                }
            }
            updateEstimate.run();
        });
        toDatePicker.addValueChangeListener(e -> {
            LocalDate newTo = e.getValue();
            if (newTo != null) {
                if (newTo.isBefore(today)) {
                    toDatePicker.setValue(today);
                    return;
                }
                if (fromDatePicker.getValue() != null && newTo.isBefore(fromDatePicker.getValue())) {
                    fromDatePicker.setValue(newTo);
                }
            }
            updateEstimate.run();
        });

        Button checkButton = new Button(getTranslation("user.booking.checkAvailability"), e -> updateEstimate.run());

        confirmButton.addClickListener(e -> {
            LocalDate from = fromDatePicker.getValue();
            LocalDate to = toDatePicker.getValue();
            try {
                if (from.isAfter(today)) {
                    this.reserveService.createReservation(car.getCarId(), customer.getCustomerId(), from, to);
                    Notification.show(getTranslation("user.booking.success.future"));
                } else {
                    this.rentalService.startRental(car.getCarId(), customer.getCustomerId(), from, to);
                    Notification.show(getTranslation("user.booking.success.immediate"));
                }
                dialog.close();
                this.applyFilters();
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage());
            }
        });

        Button cancelButton = new Button(getTranslation("car.cancel"), e -> dialog.close());

        VerticalLayout content = new VerticalLayout(carInfo, fromDatePicker, toDatePicker, checkButton, availabilitySpan, bookingTypeSpan, estimatedFeeSpan);
        content.setPadding(false);
        content.setSpacing(true);

        dialog.add(content);
        dialog.getFooter().add(cancelButton, confirmButton);
        updateEstimate.run();
        dialog.open();
    }

    private Customer getCurrentCustomer() {
        String username = this.authenticationContext.getPrincipalName().orElse(null);
        if (username == null) {
            return null;
        }
        AppUser appUser = this.userDetailsService.findByUsername(username);
        return appUser != null ? appUser.getCustomer() : null;
    }

    private void applyFilters() {
        String query = this.searchField.getValue() != null ? this.searchField.getValue().trim().toLowerCase() : "";
        Category selectedCategory = this.categoryFilter.getValue();

        List<Car> filtered = this.carService.listAvailable().stream()
                .filter(car -> query.isEmpty() ||
                        (car.getLicensePlate() != null && car.getLicensePlate().toLowerCase().contains(query)) ||
                        (car.getCarManufacturer() != null && car.getCarManufacturer().toLowerCase().contains(query)) ||
                        (car.getCarModel() != null && car.getCarModel().toLowerCase().contains(query)))
                .filter(car -> selectedCategory == null ||
                        (car.getCategory() != null && selectedCategory.getCategoryId().equals(car.getCategory().getCategoryId())))
                .toList();

        this.grid.setItems(filtered);
    }

    private void resetFilters() {
        this.searchField.clear();
        this.categoryFilter.clear();
        this.applyFilters();
    }

    private String formatCategoryName(String categoryName) {
        if (categoryName == null) {
            return "-";
        }
        String key = "category.type." + categoryName;
        String translation = getTranslation(key);
        return translation.startsWith("!") ? categoryName : translation;
    }

    @Override
    public String getPageTitle() {
        return getTranslation("user.catalog.title") + " | Car Manager";
    }
}
