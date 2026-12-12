package hu.mik.pte.prog5.carmanager.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import hu.mik.pte.prog5.carmanager.model.Customer;
import hu.mik.pte.prog5.carmanager.service.CustomerService;
import hu.mik.pte.prog5.carmanager.service.RentalService;
import hu.mik.pte.prog5.carmanager.service.ReserveService;
import hu.mik.pte.prog5.carmanager.views.layout.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;

@Route(value = "customers", layout = MainLayout.class)
@RolesAllowed("ADMIN")
public class CustomerListView extends VerticalLayout implements HasDynamicTitle {

    private final CustomerService customerService;
    private final RentalService rentalService;
    private final ReserveService reserveService;

    private final Grid<Customer> grid = new Grid<>(Customer.class, false);
    private final TextField searchField = new TextField();
    private final Select<String> vipFilter = new Select<>();

    public CustomerListView(CustomerService customerService,
                            RentalService rentalService,
                            ReserveService reserveService) {
        this.customerService = customerService;
        this.rentalService = rentalService;
        this.reserveService = reserveService;

        this.setSizeFull();
        this.setPadding(false);

        H3 viewTitle = new H3(getTranslation("customer.list.title"));

        this.searchField.setPlaceholder(getTranslation("customer.filter.searchPlaceholder"));
        this.searchField.setClearButtonVisible(true);
        this.searchField.setValueChangeMode(ValueChangeMode.LAZY);
        this.searchField.addValueChangeListener(e -> this.applyFilters());

        this.vipFilter.setPlaceholder(getTranslation("customer.filter.allTypes"));
        this.vipFilter.setEmptySelectionAllowed(true);
        this.vipFilter.setEmptySelectionCaption(getTranslation("customer.filter.allTypes"));
        this.vipFilter.setItems("VIP", "REGULAR");
        this.vipFilter.setItemLabelGenerator(type -> {
            if ("VIP".equals(type)) {
                return getTranslation("customer.type.vip");
            } else if ("REGULAR".equals(type)) {
                return getTranslation("customer.type.regular");
            }
            return getTranslation("customer.filter.allTypes");
        });
        this.vipFilter.setWidth("180px");
        this.vipFilter.addValueChangeListener(e -> this.applyFilters());

        Button resetButton = new Button(getTranslation("filter.reset"), e -> this.resetFilters());

        HorizontalLayout filterBar = new HorizontalLayout(this.searchField, this.vipFilter, resetButton);
        filterBar.setWidthFull();
        filterBar.setAlignItems(Alignment.CENTER);
        filterBar.expand(this.searchField);

        this.grid.addColumn(Customer::getCustomerId)
                .setHeader(getTranslation("category.id"))
                .setAutoWidth(true)
                .setFlexGrow(0);

        this.grid.addColumn(Customer::getFullName)
                .setHeader(getTranslation("customer.name"))
                .setAutoWidth(true);

        this.grid.addColumn(Customer::getEmail)
                .setHeader(getTranslation("customer.email"))
                .setAutoWidth(true);

        this.grid.addComponentColumn(this::createVipBadge)
                .setHeader(getTranslation("customer.vipStatus"))
                .setAutoWidth(true);

        this.grid.addColumn(c -> this.rentalService.getCustomerHistory(c.getCustomerId()).size())
                .setHeader(getTranslation("customer.rentalCount"))
                .setAutoWidth(true);

        this.grid.addColumn(c -> this.reserveService.listByCustomer(c.getCustomerId()).size())
                .setHeader(getTranslation("customer.reserveCount"))
                .setAutoWidth(true);

        this.grid.setEmptyStateText(getTranslation("customer.list.empty"));

        this.add(viewTitle, filterBar, this.grid);
        this.applyFilters();
    }

    private Span createVipBadge(Customer customer) {
        Span badge;
        if (Boolean.TRUE.equals(customer.getIsRegularCustomer())) {
            badge = new Span(getTranslation("customer.type.vip"));
            badge.getElement().getThemeList().add("badge success");
        } else {
            badge = new Span(getTranslation("customer.type.regular"));
            badge.getElement().getThemeList().add("badge contrast");
        }
        return badge;
    }

    private void applyFilters() {
        String query = this.searchField.getValue() != null ? this.searchField.getValue().trim().toLowerCase() : "";
        String vip = this.vipFilter.getValue();

        List<Customer> filtered = this.customerService.list().stream()
                .filter(c -> query.isEmpty() ||
                        (c.getFullName() != null && c.getFullName().toLowerCase().contains(query)) ||
                        (c.getEmail() != null && c.getEmail().toLowerCase().contains(query)))
                .filter(c -> {
                    if ("VIP".equals(vip)) {
                        return Boolean.TRUE.equals(c.getIsRegularCustomer());
                    } else if ("REGULAR".equals(vip)) {
                        return !Boolean.TRUE.equals(c.getIsRegularCustomer());
                    }
                    return true;
                })
                .toList();

        this.grid.setItems(filtered);
    }

    private void resetFilters() {
        this.searchField.clear();
        this.vipFilter.clear();
        this.applyFilters();
    }

    @Override
    public String getPageTitle() {
        return getTranslation("customer.list.title") + " | Car Manager";
    }
}
