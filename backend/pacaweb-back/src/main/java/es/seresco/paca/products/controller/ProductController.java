package es.seresco.paca.products.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.seresco.core.controller.AbstractBaseController;
import es.seresco.curvit.model.Product;
import es.seresco.curvit.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping(value = AbstractBaseController.API_BASE + "/products")
public class ProductController extends AbstractBaseController{
	
	@Autowired 
	private ProductService productService;
	
	@Operation(summary= "Operacion")
	@GetMapping(path="/all")
	public ResponseEntity<List<Product>> getProducts(){
		System.out.println("Aqui entró");
		return new ResponseEntity<>(this.productService.getAllProducts(), HttpStatus.OK);
	}

}
