package com.fooddonation;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class FileStorage {
    private final Path directory = Path.of("data");
    public FileStorage() throws IOException { Files.createDirectories(directory); for (String f : List.of("donors.txt", "ngos.txt", "donations.txt")) { Path p=directory.resolve(f); if (!Files.exists(p)) Files.createFile(p); } }
    private List<String> read(String file) throws IOException { return Files.readAllLines(directory.resolve(file), StandardCharsets.UTF_8); }
    private void add(String file, String row) throws IOException { Files.writeString(directory.resolve(file), row+System.lineSeparator(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND); }
    private String enc(String s) { return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }
    private String dec(String s) { return new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8); }
    private String[] fields(String row) { return Arrays.stream(row.split("\\t", -1)).map(this::dec).toArray(String[]::new); }
    public List<Donor> donors() throws IOException { return read("donors.txt").stream().filter(s->!s.isBlank()).map(s->fields(s)).map(a->new Donor(a[0],a[1],a[2])).toList(); }
    public List<NGO> ngos() throws IOException { return read("ngos.txt").stream().filter(s->!s.isBlank()).map(s->fields(s)).map(a->new NGO(a[0],a[1],a[2],a[3])).toList(); }
    public List<FoodDonation> donations() throws IOException { return read("donations.txt").stream().filter(s->!s.isBlank()).map(s->fields(s)).map(a->new FoodDonation(a[0],a[1],Integer.parseInt(a[2]),a[3],a[4],a[5])).toList(); }
    private String row(String... values) { return String.join("\t", Arrays.stream(values).map(this::enc).toList()); }
    public void addDonor(Donor d) throws IOException { add("donors.txt",row(d.name(),d.phone(),d.address())); }
    public void addNgo(NGO n) throws IOException { add("ngos.txt",row(n.name(),n.phone(),n.address(),n.need())); }
    public void addDonation(FoodDonation d) throws IOException { add("donations.txt",row(d.donor(),d.food(),String.valueOf(d.quantity()),d.unit(),d.expiry(),d.status())); }
    public void updateDonation(int index, FoodDonation d) throws IOException { List<FoodDonation> all=new ArrayList<>(donations()); all.set(index,d); Files.write(directory.resolve("donations.txt"),all.stream().map(x->row(x.donor(),x.food(),String.valueOf(x.quantity()),x.unit(),x.expiry(),x.status())).toList(),StandardCharsets.UTF_8); }
}
