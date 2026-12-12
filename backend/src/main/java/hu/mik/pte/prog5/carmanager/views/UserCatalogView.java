package hu.mik.pte.prog5.carmanager.views;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import hu.mik.pte.prog5.carmanager.views.layout.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "browse", layout = MainLayout.class)
@RolesAllowed("USER")
public class UserCatalogView extends VerticalLayout implements HasDynamicTitle {

    public UserCatalogView() {
        this.setSizeFull();
        this.setPadding(false);

        H3 title = new H3(getTranslation("user.catalog.title"));
        Paragraph welcome = new Paragraph(getTranslation("user.catalog.welcome"));

        this.add(title, welcome);
    }

    @Override
    public String getPageTitle() {
        return getTranslation("user.catalog.title") + " | Car Manager";
    }
}
