package com.example.demo.bootstrap;

import com.example.demo.domain.InhousePart;
import com.example.demo.domain.OutsourcedPart;
import com.example.demo.domain.Part;
import com.example.demo.domain.Product;
import com.example.demo.repositories.OutsourcedPartRepository;
import com.example.demo.repositories.PartRepository;
import com.example.demo.repositories.ProductRepository;
import com.example.demo.service.OutsourcedPartService;
import com.example.demo.service.OutsourcedPartServiceImpl;
import com.example.demo.service.ProductService;
import com.example.demo.service.ProductServiceImpl;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
// import java.util.Optional;
import java.util.HashSet;
import java.util.Set;
/**
 *
 *
 *
 *
 */
@Component
public class BootStrapData implements CommandLineRunner {

    private final PartRepository partRepository;
    private final ProductRepository productRepository;

    private final OutsourcedPartRepository outsourcedPartRepository;

    public BootStrapData(PartRepository partRepository, ProductRepository productRepository, OutsourcedPartRepository outsourcedPartRepository) {
        this.partRepository = partRepository;
        this.productRepository = productRepository;
        this.outsourcedPartRepository=outsourcedPartRepository;
    }

    @Override
    public void run(String... args) throws Exception {

       /*
        OutsourcedPart o= new OutsourcedPart();
        o.setCompanyName("Western Governors University");
        o.setName("out test");
        o.setInv(5);
        o.setPrice(20.0);
        o.setId(100L);
        outsourcedPartRepository.save(o);
        OutsourcedPart thePart=null;
        List<OutsourcedPart> outsourcedParts=(List<OutsourcedPart>) outsourcedPartRepository.findAll();
        for(OutsourcedPart part:outsourcedParts){
            if(part.getName().equals("out test"))thePart=part;
        }

        System.out.println(thePart.getCompanyName());
        */
        List<OutsourcedPart> outsourcedParts = (List<OutsourcedPart>) outsourcedPartRepository.findAll();
        for (OutsourcedPart part : outsourcedParts) {
            System.out.println(part.getName() + " " + part.getCompanyName());
        }

        /*
        Product bicycle= new Product("bicycle",100.0,15);
        Product unicycle= new Product("unicycle",100.0,15);
        productRepository.save(bicycle);
        productRepository.save(unicycle);
        */

        Set<Product> productSet = new HashSet<Product>();
        Set<Part> partSet = new HashSet<>();

        Product singleSeat = new Product(1, "Single Rider", 100.00, 10);
        Product doubleSeat = new Product(2, "Double Rider", 150.00, 8);
        Product triSeat = new Product(3, "Tri-Rider", 200.00, 5);
        Product baseWagon = new Product(4, "Wagon", 220.00, 5);
        Product deluxeWagon = new Product(5, "XL Wagon", 250.00, 5);

        productSet.add(singleSeat);
        productSet.add(doubleSeat);
        productSet.add(triSeat);
        productSet.add(baseWagon);
        productSet.add(deluxeWagon);

        Part wheels = new InhousePart();
        wheels.setId(1);
        wheels.setName("Wheels");
        wheels.setPrice(44.99);
        wheels.setInv(15);
        wheels.setMinInv(2);
        wheels.setMaxInv(19);

        Part handles = new InhousePart();
        handles.setId(2);
        handles.setName("Handles");
        handles.setPrice(75.99);
        handles.setInv(10);
        handles.setMinInv(2);
        handles.setMaxInv(19);

        Part console = new InhousePart();
        console.setId(3);
        console.setName("Console");
        console.setPrice(80.00);
        console.setInv(5);
        console.setMinInv(2);
        console.setMaxInv(19);

        Part cushion = new InhousePart();
        cushion.setId(4);
        cushion.setName("Cushion");
        cushion.setPrice(90.00);
        cushion.setInv(10);
        cushion.setMinInv(2);
        cushion.setMaxInv(19);

        Part body = new InhousePart();
        body.setId(5);
        body.setName("Body");
        body.setPrice(120.00);
        body.setInv(5);
        body.setMinInv(2);
        body.setMaxInv(19);

        partSet.add(wheels);
        partSet.add(handles);
        partSet.add(console);
        partSet.add(cushion);
        partSet.add(body);

        if (partRepository.count() == 0 && productRepository.count() == 0) {
            productRepository.saveAll(productSet);
            partRepository.saveAll(partSet);
        }

        System.out.println("Started in Bootstrap");
        System.out.println("Number of Products" + productRepository.count());
        System.out.println(productRepository.findAll());
        System.out.println("Number of Parts" + partRepository.count());
        System.out.println(partRepository.findAll());

    }
}
