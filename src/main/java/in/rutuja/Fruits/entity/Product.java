package in.rutuja.Fruits.entity;



import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String productName;
    private String imagePath;

    private double price500gm;
    private double price1kg;
    private double price2kg;
    private double price5kg;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public String getImagePath() {
		return imagePath;
	}

	public void setImagePath(String imagePath) {
		this.imagePath = imagePath;
	}

	public double getPrice500gm() {
		return price500gm;
	}

	public void setPrice500gm(double price500gm) {
		this.price500gm = price500gm;
	}

	public double getPrice1kg() {
		return price1kg;
	}

	public void setPrice1kg(double price1kg) {
		this.price1kg = price1kg;
	}

	public double getPrice2kg() {
		return price2kg;
	}

	public void setPrice2kg(double price2kg) {
		this.price2kg = price2kg;
	}

	public double getPrice5kg() {
		return price5kg;
	}

	public void setPrice5kg(double price5kg) {
		this.price5kg = price5kg;
	}

	public Category getCategory() {
		return category;
	}

	public void setCategory(Category category2) {
		this.category = category2;
	}

	public void setCategory(java.util.Locale.Category category2) {
		// TODO Auto-generated method stub
		
	}

    
}


