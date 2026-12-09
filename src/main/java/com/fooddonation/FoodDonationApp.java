package com.fooddonation;

import javafx.application.Application;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

public class FoodDonationApp extends Application {
    private FileStorage storage;
    private final ObservableList<FoodDonation> donations=FXCollections.observableArrayList();
    private final ObservableList<Donor> donors=FXCollections.observableArrayList();
    private final ObservableList<NGO> ngos=FXCollections.observableArrayList();
    private final List<Label> metricCards=new ArrayList<>();
    private Label summary;
    public void start(Stage stage) throws Exception {
        storage=new FileStorage(); refresh();
        TabPane tabs=new TabPane(); tabs.getTabs().addAll(tab("Dashboard",dashboard()),tab("Donations",donationPage()),tab("Donors",peoplePage(true)),tab("NGOs",peoplePage(false)),tab("Matching",matchingPage()));
        Label brand=new Label("FOODSHARE"); brand.getStyleClass().add("brand");
        Label subtitle=new Label("Connecting surplus food with communities"); subtitle.getStyleClass().add("subtitle");
        VBox header=new VBox(5,brand,subtitle); header.getStyleClass().add("header");
        VBox root=new VBox(0,header,tabs); root.getStyleClass().add("app-root");
        Scene scene=new Scene(root,900,620); scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm()); stage.setTitle("Food Donation Management"); stage.setScene(scene); stage.show();
    }
    private Tab tab(String name,javafx.scene.Node content){Tab t=new Tab(name,content);t.setClosable(false);return t;}
    private VBox page(String title){VBox b=new VBox(14);b.setPadding(new Insets(22));Label heading=new Label(title);heading.getStyleClass().add("page-title");b.getChildren().add(heading);return b;}
    private VBox dashboard(){VBox b=page("Community overview");HBox cards=new HBox(12);cards.getStyleClass().add("metrics");summary=new Label();summary.getStyleClass().add("metric-text");for(String item:List.of("Donors","NGOs","Donations","Available")){Label card=new Label(item+"\n0");card.getStyleClass().add("metric-card");metricCards.add(card);HBox.setHgrow(card,Priority.ALWAYS);card.setMaxWidth(Double.MAX_VALUE);cards.getChildren().add(card);}Label recent=new Label("Recent donations");recent.getStyleClass().add("section-title");ListView<FoodDonation> list=new ListView<>(donations);VBox.setVgrow(list,Priority.ALWAYS);b.getChildren().addAll(cards,summary,recent,list);return b;}
    private VBox donationPage(){VBox b=page("Manage donations"); TextField food=new TextField(),quantity=new TextField(),unit=new TextField("servings"); DatePicker expiry=new DatePicker(LocalDate.now().plusDays(1)); ComboBox<String> donor=new ComboBox<>(); ListView<FoodDonation> list=new ListView<>(donations); refreshDonorChoices(donor);
        Button add=new Button("Add donation");add.setOnAction(e->{try{int q=Integer.parseInt(quantity.getText().trim());if(q<1)throw new IllegalArgumentException();storage.addDonation(new FoodDonation(donor.getValue(),food.getText().trim(),q,unit.getText().trim(),expiry.getValue().toString(),"Available"));refresh();food.clear();quantity.clear();}catch(Exception ex){error("Enter valid food, quantity, donor, and expiry.");}});
        Button done=new Button("Mark selected as matched");done.setOnAction(e->{int i=list.getSelectionModel().getSelectedIndex();if(i>=0)try{FoodDonation d=donations.get(i);storage.updateDonation(i,new FoodDonation(d.donor(),d.food(),d.quantity(),d.unit(),d.expiry(),"Matched"));refresh();}catch(IOException ex){error(ex.getMessage());}});
        for(Control c:List.of(donor,food,quantity,unit,expiry))c.setMaxWidth(Double.MAX_VALUE);Label hint=new Label("Add food details below. Records are saved automatically on this computer.");hint.getStyleClass().add("hint");b.getChildren().addAll(hint,new Label("Donor"),donor,new Label("Food"),food,new Label("Quantity"),quantity,new Label("Unit"),unit,new Label("Expiry date"),expiry,add,list,done);return b;}
    private VBox peoplePage(boolean isDonor){VBox b=page(isDonor?"Register donor":"Register NGO");TextField name=new TextField(),phone=new TextField(),address=new TextField(),need=new TextField();ListView<?> list=isDonor?new ListView<>(donors):new ListView<>(ngos);Button save=new Button(isDonor?"Register donor":"Register NGO");save.setOnAction(e->{try{if(name.getText().isBlank()||phone.getText().isBlank()||address.getText().isBlank())throw new IllegalArgumentException();if(isDonor)storage.addDonor(new Donor(name.getText().trim(),phone.getText().trim(),address.getText().trim()));else storage.addNgo(new NGO(name.getText().trim(),phone.getText().trim(),address.getText().trim(),need.getText().trim()));refresh();}catch(Exception ex){error("Complete the required fields before saving.");}});b.getChildren().addAll(new Label("Name"),name,new Label("Phone"),phone,new Label("Address"),address);if(!isDonor)b.getChildren().addAll(new Label("Food need"),need);b.getChildren().addAll(save,list);return b;}
    private VBox matchingPage(){VBox b=page("Match available food with registered NGOs");ListView<FoodDonation> available=new ListView<>();ListView<NGO> ngoList=new ListView<>(ngos);Button match=new Button("Mark donation as matched");match.setOnAction(e->{FoodDonation d=available.getSelectionModel().getSelectedItem();int i=donations.indexOf(d);if(i>=0)try{storage.updateDonation(i,new FoodDonation(d.donor(),d.food(),d.quantity(),d.unit(),d.expiry(),"Matched with "+(ngoList.getSelectionModel().getSelectedItem()==null?"NGO":ngoList.getSelectionModel().getSelectedItem().name())));refresh();available.setItems(FXCollections.observableArrayList(donations.stream().filter(x->x.status().equals("Available")).toList()));}catch(IOException ex){error(ex.getMessage());}});available.setItems(FXCollections.observableArrayList(donations.stream().filter(x->x.status().equals("Available")).toList()));b.getChildren().addAll(new Label("Available donations"),available,new Label("NGOs"),ngoList,match);return b;}
    private void refreshDonorChoices(ComboBox<String> box){box.setItems(FXCollections.observableArrayList(donors.stream().map(Donor::name).toList()));if(!donors.isEmpty())box.getSelectionModel().selectFirst();}
    private void refresh() throws IOException {donors.setAll(storage.donors());ngos.setAll(storage.ngos());donations.setAll(storage.donations());if(summary!=null){long available=donations.stream().filter(d->d.status().equals("Available")).count();summary.setText("Currently tracking "+donations.size()+" donations, with "+available+" available for matching.");long[] counts={donors.size(),ngos.size(),donations.size(),available};for(int i=0;i<metricCards.size();i++)metricCards.get(i).setText(List.of("Donors","NGOs","Donations","Available").get(i)+"\n"+counts[i]);}}
    private void error(String message){new Alert(Alert.AlertType.ERROR,message,ButtonType.OK).showAndWait();}
    public static void main(String[] args){launch(args);}
}
