package com.pluralsight.sneakerdrops;

import com.pluralsight.sneakerdrops.data.BrandRepository;
import com.pluralsight.sneakerdrops.data.SneakerRepository;
import com.pluralsight.sneakerdrops.models.Brand;
import com.pluralsight.sneakerdrops.models.Sneaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class StartUpRunner implements CommandLineRunner {
    private final BrandRepository brandRepository;
    private  final SneakerRepository sneakerRepository;
    @Autowired
    public StartUpRunner(BrandRepository brandRepository, SneakerRepository sneakerRepository) {
        this.brandRepository = brandRepository;
        this.sneakerRepository = sneakerRepository;
    }

    @Override
    public void run(String... args) throws Exception {
    seedData();
        Scanner userScanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
                System.out.println("""
                        === Sneaker Library ===
                        1) List all Games
                        2) Find by Year
                        3) Find by Model
                        4) Find by Price
                        5) Advanced Search (price + year)
                        6) View by ID
                        7) Add new Sneaker
                        0) Quit
                        =======================
                """);

            switch(userScanner.nextInt()){
                case 1 -> listSneakers();
                case 2 -> findByReleaseYear(userScanner);
                case 3 -> findByModel(userScanner);
                case 4 -> findByPrice(userScanner);
                case 5 -> advancedSearch(userScanner);
                case 6 -> viewById(userScanner);
                case 7 -> addSneaker(userScanner);
                case 8 -> updatePrice(userScanner);
                case 9 -> deleteSneaker(userScanner);
                case 0 -> running = false;
                default -> System.out.println("Unknown option");
            }

        }

    }

    private void findByReleaseYear(Scanner scanner){
        System.out.println("Release Year:");
        int year = scanner.nextInt();

        for (Sneaker sneaker : sneakerRepository.findByReleaseYear(year)) {
            System.out.println(sneaker.getModel() + "\n Release Year :( " + sneaker.getReleaseYear() +" ) ");

        }
    }
    private void findByModel(Scanner scanner){
        scanner.nextLine();
        System.out.println("model:");
        String model = scanner.nextLine();

        for (Sneaker sneaker : sneakerRepository.findByModelContaining(model)) {
            System.out.println("\n model : " + sneaker.getModel());

        }
    }
    private void findByPrice(Scanner scanner){

        System.out.println("Price:");
        double price = scanner.nextDouble();

        for (Sneaker sneaker : sneakerRepository.findByPriceLessThan(price)) {
            System.out.println(sneaker.getModel() + "\n Price :( " + sneaker.getPrice() +" ) ");

        }
    }
    private void listSneakers() {
        System.out.println(" You have " + sneakerRepository.count() + "Sneakers");
        for (Sneaker s : sneakerRepository.findAll()) {
            System.out.println(s.getId() + " - "  + s.getModel() +  " _ " + s.getReleaseYear() +  " - " + s.getPrice());

        }
    }
    private void advancedSearch(Scanner scanner){
        System.out.println("Max price: ");
        double maxPrice = scanner.nextDouble();
        System.out.println("Release on or after Year: ");
        int minYear = scanner.nextInt();
        for (Sneaker s : sneakerRepository.search(maxPrice, minYear)) {
            System.out.println(s.getModel() + "|" + s.getPrice() + "|" + s.getReleaseYear());
        }

    }
    private void viewById(Scanner scanner){
        System.out.println("Sneaker ID: ");
        long id = scanner.nextLong();
        Sneaker sneaker = sneakerRepository.findById(id).orElse(null);
        if (sneaker == null){
            System.out.println("No Sneakers with that ID");
        }else {
            System.out.println(sneaker.getId() +  "|" + sneaker.getModel() + "|" + sneaker.getPrice());
        }
    }
    private void addSneaker(Scanner scanner){
        scanner.nextLine();
        System.out.println("Enter Model(name): ");
        String name = scanner.nextLine();
        System.out.println("Enter price: ");
        double price = scanner.nextDouble();
        System.out.println("Enter Year Released: ");
        int year = scanner.nextInt();
        sneakerRepository.save(new Sneaker(year,price,name));
        System.out.println("Sneakers Added!");
    }
    private void updatePrice(Scanner scanner){
        System.out.println("Sneaker ID: ");
        long id = scanner.nextLong();
        Sneaker sneaker = sneakerRepository.findById(id).orElseThrow(() -> new RuntimeException("No Sneaker with id " + id));
        System.out.print("New Price: ");
        sneaker.setPrice(scanner.nextDouble());
        sneakerRepository.save(sneaker);
        System.out.println("Updated!");
    }
    private void deleteSneaker(Scanner scanner) {
        System.out.print("Game id: ");
        long id = scanner.nextLong();
        if (sneakerRepository.existsById(id)) {
            sneakerRepository.deleteById(id);
            System.out.println("Deleted.");
        } else {
            System.out.println("No Sneaker with that id.");
        }
    }
    private void seedData(){
        if (brandRepository.count() == 0){
            brandRepository.save(new Brand("Nike"));
            brandRepository.save(new Brand("Jordan"));
            brandRepository.save(new Brand("Adidas"));
            brandRepository.save(new Brand("New Balance"));
        }
        if (sneakerRepository.count() == 0){
            sneakerRepository.save(new Sneaker(1982, 89.99, "Nike Air Force 1"));
            sneakerRepository.save(new Sneaker(1985, 64.99, "Air Jordan 1"));
            sneakerRepository.save(new Sneaker(1950, 100.00, "Samba"));
            sneakerRepository.save(new Sneaker(1988, 74.99, "Men's 574"));
        }
    }
}
