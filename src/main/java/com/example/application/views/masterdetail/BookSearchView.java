package com.example.application.views.masterdetail;

import com.example.application.data.BookSearchCriteria;
import com.example.application.data.BookSpecification;
import com.example.application.data.SampleBook;
import com.example.application.data.SamplePerson;
import com.example.application.services.SampleBookService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.LitRenderer;
import com.example.application.views.MainLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.data.VaadinSpringDataHelpers;
import org.springframework.data.jpa.domain.Specification;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.util.Base64;
import java.util.Set;
import java.util.stream.Collectors;

@PageTitle("Edistynyt kirjahaku")
@Route(value = "book-search", layout = MainLayout.class)
@Menu(order = 3, icon = LineAwesomeIconUrl.SEARCH_SOLID)
public class BookSearchView extends VerticalLayout {

    private final SampleBookService sampleBookService;

    private final TextField nameField         = new TextField("Nimi");
    private final TextField authorField       = new TextField("Kirjailija");
    private final TextField isbnField         = new TextField("ISBN");
    private final DatePicker dateFromPicker   = new DatePicker("Julkaistu aikaisintaan");
    private final DatePicker dateToPicker     = new DatePicker("Julkaistu viimeistään");
    private final TextField nameOrAuthorField = new TextField("Nimi TAI kirjailija (OR-haku)");

    private final Grid<SampleBook> grid = new Grid<>(SampleBook.class, false);

    public BookSearchView(SampleBookService sampleBookService) {
        this.sampleBookService = sampleBookService;


        addClassName("book-search-view");

        setSizeFull();
        setPadding(true);
        setSpacing(false);

        add(buildHeader());
        add(buildSearchForm());
        add(new Hr());
        add(buildGrid());

        applySearch((root, query, cb) -> cb.conjunction());
    }

    private H2 buildHeader() {
        H2 header = new H2("Edistynyt kirjahaku");


        header.getStyle()
                .set("color", "#1e40af")
                .set("font-weight", "700")
                .set("letter-spacing", "-0.02em")
                .set("margin-bottom", "var(--lumo-space-m)");

        return header;
    }

    private Div buildSearchForm() {

        Div form = new Div();
        form.addClassName("search-panel");
        form.getStyle()
                .set("margin-bottom", "var(--lumo-space-m)");

        nameField.setPlaceholder("esim. Taru...");
        nameField.setClearButtonVisible(true);

        authorField.setPlaceholder("esim. Tolkien");
        authorField.setClearButtonVisible(true);


        isbnField.setPlaceholder("esim. 978-3");
        isbnField.setClearButtonVisible(true);
        isbnField.addClassName("isbn-field");

        HorizontalLayout row1 = new HorizontalLayout(nameField, authorField, isbnField);
        row1.setWidthFull();
        row1.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.END);
        nameField.setWidthFull();
        authorField.setWidthFull();
        isbnField.setWidthFull();

        dateFromPicker.setClearButtonVisible(true);
        dateToPicker.setClearButtonVisible(true);


        nameOrAuthorField.setPlaceholder("esim. Rowling");
        nameOrAuthorField.setClearButtonVisible(true);
        nameOrAuthorField.addClassName("or-search-field");

        Span orHint = new Span("Hakee nimestä TAI kirjailijasta (OR-ehto)");


        orHint.getStyle()
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "#6366f1")
                .set("font-style", "italic");

        VerticalLayout orColumn = new VerticalLayout(nameOrAuthorField, orHint);
        orColumn.setSpacing(false);
        orColumn.setPadding(false);
        orColumn.setWidthFull();

        HorizontalLayout row2 = new HorizontalLayout(dateFromPicker, dateToPicker, orColumn);
        row2.setWidthFull();
        row2.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.START);
        dateFromPicker.setWidthFull();
        dateToPicker.setWidthFull();

        Button searchButton = new Button("Hae", e -> performSearch());

        searchButton.addClassName("search-button");

        searchButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button clearButton = new Button("Tyhjennä", e -> clearAndReset());

        clearButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);


        HorizontalLayout buttons = new HorizontalLayout(searchButton, clearButton);
        buttons.getStyle().set("margin-top", "var(--lumo-space-s)");

        form.add(row1, row2, buttons);
        return form;
    }

    private Grid<SampleBook> buildGrid() {
        LitRenderer<SampleBook> imageRenderer = LitRenderer
                .<SampleBook>of("<img style='height: 64px' src=${item.image} />")
                .withProperty("image", book -> {
                    if (book.getImage() != null) {
                        return "data:image;base64," + Base64.getEncoder().encodeToString(book.getImage());
                    }
                    return "";
                });

        grid.addColumn(imageRenderer).setHeader("Kuva").setWidth("76px").setFlexGrow(0);
        grid.addColumn("name").setHeader("Nimi").setAutoWidth(true).setSortable(true);
        grid.addColumn("author").setHeader("Kirjailija").setAutoWidth(true).setSortable(true);
        grid.addColumn("publicationDate").setHeader("Julkaisupäivä").setAutoWidth(true).setSortable(true);
        grid.addColumn("pages").setHeader("Sivut").setAutoWidth(true).setSortable(true);
        grid.addColumn("isbn").setHeader("ISBN").setAutoWidth(true);
        grid.addColumn(book -> formatPersons(book.getSamplePersons()))
                .setHeader("Henkilöt").setAutoWidth(true).setFlexGrow(1);


        grid.addThemeVariants(
                GridVariant.LUMO_NO_BORDER,
                GridVariant.LUMO_ROW_STRIPES
        );


        grid.getStyle()
                .set("margin-top", "var(--lumo-space-m)")
                .set("flex-grow", "1");

        grid.setSizeFull();
        grid.setMinHeight("400px");

        return grid;
    }

    private void performSearch() {
        BookSearchCriteria criteria = new BookSearchCriteria();
        criteria.setName(nameField.getValue());
        criteria.setAuthor(authorField.getValue());
        criteria.setIsbn(isbnField.getValue());
        criteria.setPublicationDateFrom(dateFromPicker.getValue());
        criteria.setPublicationDateTo(dateToPicker.getValue());
        criteria.setNameOrAuthor(nameOrAuthorField.getValue());

        applySearch(BookSpecification.withCriteria(criteria));
    }

    private void clearAndReset() {
        nameField.clear();
        authorField.clear();
        isbnField.clear();
        dateFromPicker.clear();
        dateToPicker.clear();
        nameOrAuthorField.clear();
        applySearch((root, query, cb) -> cb.conjunction());
    }

    private void applySearch(Specification<SampleBook> spec) {
        grid.setItems(query ->
                sampleBookService
                        .list(VaadinSpringDataHelpers.toSpringPageRequest(query), spec)
                        .stream()
        );
    }

    private String formatPersons(Set<SamplePerson> persons) {
        if (persons == null || persons.isEmpty()) return "–";
        return persons.stream()
                .map(p -> p.getFirstName() + " " + p.getLastName())
                .collect(Collectors.joining(", "));
    }
}