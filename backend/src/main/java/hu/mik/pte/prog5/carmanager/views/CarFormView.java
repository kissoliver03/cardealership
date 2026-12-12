package hu.mik.pte.prog5.carmanager.views;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import hu.mik.pte.prog5.carmanager.model.Car;
import hu.mik.pte.prog5.carmanager.model.CarStatus;
import hu.mik.pte.prog5.carmanager.model.Category;
import hu.mik.pte.prog5.carmanager.service.CarService;
import hu.mik.pte.prog5.carmanager.service.CategoryService;
import hu.mik.pte.prog5.carmanager.service.ServiceLogService;
import hu.mik.pte.prog5.carmanager.views.layout.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Route(value = "cars/new", layout = MainLayout.class)
@RouteAlias(value = "cars/:id/edit", layout = MainLayout.class)
@RolesAllowed("ADMIN")
public class CarFormView extends VerticalLayout implements BeforeEnterObserver, HasDynamicTitle {

    private final CarService carService;
    private final CategoryService categoryService;
    private final ServiceLogService serviceLogService;

    private final BeanValidationBinder<Car> binder = new BeanValidationBinder<>(Car.class);
    private Car car;
    private CarStatus originalStatus;

    private final H3 title = new H3();
    private final TextField licensePlate = new TextField();
    private final TextField carManufacturer = new TextField();
    private final TextField carModel = new TextField();
    private final ComboBox<Category> categoryBox = new ComboBox<>();
    private final IntegerField mileage = new IntegerField();
    private final Select<CarStatus> statusSelect = new Select<>();

    private final VerticalLayout serviceSection = new VerticalLayout();
    private final DatePicker serviceFromDate = new DatePicker();
    private final DatePicker serviceToDate = new DatePicker();
    private final TextArea serviceDescription = new TextArea();
    private final BigDecimalField serviceFee = new BigDecimalField();

    public CarFormView(CarService carService, CategoryService categoryService, ServiceLogService serviceLogService) {
        this.carService = carService;
        this.categoryService = categoryService;
        this.serviceLogService = serviceLogService;

        this.setMaxWidth("600px");
        this.getStyle().set("margin", "0 auto");

        licensePlate.setLabel(getTranslation("car.form.licensePlate"));
        carManufacturer.setLabel(getTranslation("car.form.make"));
        carModel.setLabel(getTranslation("car.form.model"));
        categoryBox.setLabel(getTranslation("car.form.category"));
        mileage.setLabel(getTranslation("car.form.mileage"));
        statusSelect.setLabel(getTranslation("car.form.status"));

        List<Category> categories = categoryService.list();
        categoryBox.setItems(categories);
        categoryBox.setItemLabelGenerator(cat -> {
            String key = "category.type." + cat.getCategoryName();
            String name = getTranslation(key);
            if (name.startsWith("!")) {
                name = cat.getCategoryName();
            }
            return name + " (" + cat.getDailyFee() + " " + getTranslation("app.dailyFeeUnit") + ")";
        });

        statusSelect.setItems(CarStatus.values());
        statusSelect.setItemLabelGenerator(status -> getTranslation("status." + status.name()));
        statusSelect.setValue(CarStatus.AVAILABLE);

        binder.forField(licensePlate).bind("licensePlate");
        binder.forField(carManufacturer).bind("carManufacturer");
        binder.forField(carModel).bind("carModel");
        binder.forField(mileage).bind("mileage");
        binder.forField(statusSelect).bind("status");

        binder.forField(categoryBox)
                .asRequired(getTranslation("car.form.category.required"))
                .bind(Car::getCategory, Car::setCategory);

        FormLayout formLayout = new FormLayout(
                licensePlate,
                categoryBox,
                carManufacturer,
                carModel,
                mileage,
                statusSelect
        );

        H4 serviceHeading = new H4(getTranslation("service.form.heading"));
        serviceHeading.getStyle().set("margin", "0");

        LocalDate today = LocalDate.now();
        serviceFromDate.setLabel(getTranslation("service.form.fromDate"));
        serviceFromDate.setValue(today);
        serviceFromDate.setWidthFull();

        serviceToDate.setLabel(getTranslation("service.form.toDate"));
        serviceToDate.setValue(today.plusDays(3));
        serviceToDate.setWidthFull();

        serviceFromDate.addValueChangeListener(e -> {
            LocalDate newFrom = e.getValue();
            if (newFrom != null && serviceToDate.getValue() != null && serviceToDate.getValue().isBefore(newFrom)) {
                serviceToDate.setValue(newFrom);
            }
        });
        serviceToDate.addValueChangeListener(e -> {
            LocalDate newTo = e.getValue();
            if (newTo != null && serviceFromDate.getValue() != null && newTo.isBefore(serviceFromDate.getValue())) {
                serviceFromDate.setValue(newTo);
            }
        });

        serviceDescription.setLabel(getTranslation("service.form.description"));
        serviceDescription.setWidthFull();

        serviceFee.setLabel(getTranslation("service.form.fee"));
        serviceFee.setWidthFull();

        FormLayout serviceFormLayout = new FormLayout(
                serviceFromDate,
                serviceToDate,
                serviceFee,
                serviceDescription
        );
        serviceFormLayout.setColspan(serviceDescription, 2);

        serviceSection.setPadding(true);
        serviceSection.setWidthFull();
        serviceSection.getStyle()
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background-color", "var(--lumo-contrast-5pct)");
        serviceSection.add(serviceHeading, serviceFormLayout);
        serviceSection.setVisible(false);

        statusSelect.addValueChangeListener(e -> {
            boolean isMaintenance = e.getValue() == CarStatus.MAINTENANCE;
            serviceSection.setVisible(isMaintenance);
        });

        Button saveButton = new Button(getTranslation("car.form.save"), e -> this.save());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button(getTranslation("car.form.cancel"), e -> UI.getCurrent().navigate(CarListView.class));

        HorizontalLayout buttons = new HorizontalLayout(saveButton, cancelButton);

        this.add(this.title, formLayout, this.serviceSection, buttons);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        this.car = event.getRouteParameters().getLong("id")
                .map(this.carService::findById)
                .orElseGet(Car::new);

        this.originalStatus = this.car.getStatus();
        this.binder.readBean(this.car);

        LocalDate today = LocalDate.now();
        this.serviceFromDate.setValue(today);
        this.serviceToDate.setValue(today.plusDays(3));
        this.serviceDescription.clear();
        this.serviceFee.clear();
        this.serviceDescription.setInvalid(false);
        this.serviceFee.setInvalid(false);

        this.serviceSection.setVisible(this.car.getStatus() == CarStatus.MAINTENANCE);

        if (this.car.getCarId() == null) {
            this.title.setText(getTranslation("car.form.new.title"));
        } else {
            this.title.setText(getTranslation("car.form.edit.title", this.car.getLicensePlate()));
        }
    }

    private void save() {
        if (!this.binder.writeBeanIfValid(this.car)) {
            return;
        }

        boolean isMaintenance = this.car.getStatus() == CarStatus.MAINTENANCE;
        boolean enteringMaintenance = isMaintenance && this.originalStatus != CarStatus.MAINTENANCE;
        boolean serviceFieldsProvided = isMaintenance && (
                (this.serviceDescription.getValue() != null && !this.serviceDescription.getValue().isBlank())
                        || this.serviceFee.getValue() != null
        );

        if (enteringMaintenance || serviceFieldsProvided) {
            boolean valid = true;

            LocalDate from = this.serviceFromDate.getValue();
            LocalDate to = this.serviceToDate.getValue();
            String desc = this.serviceDescription.getValue();
            BigDecimal fee = this.serviceFee.getValue();

            if (from == null || to == null || from.isAfter(to)) {
                Notification.show(getTranslation("service.form.invalidDates"));
                valid = false;
            }
            if (desc == null || desc.isBlank()) {
                this.serviceDescription.setInvalid(true);
                this.serviceDescription.setErrorMessage(getTranslation("service.form.description.required"));
                valid = false;
            } else {
                this.serviceDescription.setInvalid(false);
            }
            if (fee == null || fee.compareTo(BigDecimal.ZERO) <= 0) {
                this.serviceFee.setInvalid(true);
                this.serviceFee.setErrorMessage(getTranslation("service.form.fee.required"));
                valid = false;
            } else {
                this.serviceFee.setInvalid(false);
            }

            if (!valid) {
                return;
            }

            this.serviceLogService.sendToService(this.car, from, to, desc, fee);
            Notification.show(getTranslation("service.form.saved"));
        } else {
            this.carService.save(this.car);
        }

        UI.getCurrent().navigate(CarListView.class);
    }

    @Override
    public String getPageTitle() {
        if (this.car == null || this.car.getCarId() == null) {
            return getTranslation("car.form.new.title") + " | Car Manager";
        }
        return getTranslation("car.form.edit.title", this.car.getLicensePlate()) + " | Car Manager";
    }
}
