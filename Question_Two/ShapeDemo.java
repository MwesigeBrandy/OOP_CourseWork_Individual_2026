class InvalidShapeException extends RuntimeException {
    public InvalidShapeException(String message) {
        super(message);
    }
}

abstract class Shape {

    protected String color;
    protected boolean filled;

    /** Default constructor: produces a white, unfilled shape. */
    public Shape() {
        this.color = "white";
        this.filled = false;
    }

    public Shape(String color, boolean filled) {
        this.color = color;
        this.filled = filled;
    }

    public abstract double getArea();
    public abstract double getPerimeter();
    public abstract void resize(double factor);
    protected static void requirePositive(double value, String description) {
        if (value <= 0) {
            throw new InvalidShapeException(description + " must be positive, but was " + value);
        }
    }

    @Override
    public String toString() {
        return String.format("%s [colour=%s, filled=%b, area=%.2f, perimeter=%.2f]",
                getClass().getSimpleName(), color, filled, getArea(), getPerimeter());
    }
}

/** A circle defined by its radius. */
class Circle extends Shape {

    private double radius;

    /** Creates a white, unfilled circle. */
    public Circle(double radius) {
        this(radius, "white", false);
    }

    public Circle(double radius, String color, boolean filled) {
        super(color, filled);
        requirePositive(radius, "Circle radius");
        this.radius = radius;
    }

    @Override
    public double getArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public double getPerimeter() {
        return 2 * Math.PI * radius;
    }

    @Override
    public void resize(double factor) {
        requirePositive(factor, "Resize factor");
        radius *= factor;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(", radius=%.2f", radius);
    }
}

/** A rectangle defined by its width and height. */
class Rectangle extends Shape {

    private double width;
    private double height;

    /** Creates a white, unfilled rectangle. */
    public Rectangle(double width, double height) {
        this(width, height, "white", false);
    }

    public Rectangle(double width, double height, String color, boolean filled) {
        super(color, filled);
        requirePositive(width, "Rectangle width");
        requirePositive(height, "Rectangle height");
        this.width = width;
        this.height = height;
    }

    @Override
    public double getArea() {
        return width * height;
    }

    @Override
    public double getPerimeter() {
        return 2 * (width + height);
    }

    @Override
    public void resize(double factor) {
        requirePositive(factor, "Resize factor");
        width *= factor;
        height *= factor;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(", width=%.2f, height=%.2f", width, height);
    }
}

/** A triangle defined by the lengths of its three sides. */
class Triangle extends Shape {

    private double sideA;
    private double sideB;
    private double sideC;

    /** Creates a white, unfilled triangle. */
    public Triangle(double sideA, double sideB, double sideC) {
        this(sideA, sideB, sideC, "white", false);
    }

    public Triangle(double sideA, double sideB, double sideC, String color, boolean filled) {
        super(color, filled);
        requirePositive(sideA, "Triangle side a");
        requirePositive(sideB, "Triangle side b");
        requirePositive(sideC, "Triangle side c");
        if (sideA + sideB <= sideC || sideA + sideC <= sideB || sideB + sideC <= sideA) {
            throw new InvalidShapeException(
                    "Sides " + sideA + ", " + sideB + ", " + sideC + " violate the triangle inequality");
        }
        this.sideA = sideA;
        this.sideB = sideB;
        this.sideC = sideC;
    }

    @Override
    public double getArea() {
        // Heron's formula
        double s = getPerimeter() / 2.0;
        return Math.sqrt(s * (s - sideA) * (s - sideB) * (s - sideC));
    }

    @Override
    public double getPerimeter() {
        return sideA + sideB + sideC;
    }

    @Override
    public void resize(double factor) {
        requirePositive(factor, "Resize factor");
        sideA *= factor;
        sideB *= factor;
        sideC *= factor;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(", sides=(%.2f, %.2f, %.2f)", sideA, sideB, sideC);
    }
}

public class ShapeDemo {
    public static void printAreas(Shape[] shapes) {
        System.out.println("--- Areas (via Shape superclass reference) ---");
        for (Shape shape : shapes) {
            System.out.printf("%s -> area = %.2f%n", shape.getClass().getSimpleName(), shape.getArea());
        }
    }

    public static Shape largest(Shape[] shapes) {
        Shape biggest = shapes[0];
        for (Shape shape : shapes) {
            if (shape.getArea() > biggest.getArea()) {
                biggest = shape;
            }
        }
        return biggest;
    }

    public static void main(String[] args) {
        // ---- A small gallery of valid shapes ----
        Shape[] shapes = {
                new Circle(5, "red", true),
                new Rectangle(4, 6, "blue", false),
                new Triangle(3, 4, 5, "green", true)
        };

        // Requirement 4: print areas via the superclass reference, then
        // find and print the largest shape.
        printAreas(shapes);
        Shape biggest = largest(shapes);
        System.out.println("\nLargest shape: " + biggest);

        // Requirement 3: demonstrate catching InvalidShapeException when
        // an invalid triangle is created (3 + 4 <= 10, so no such triangle
        // can exist).
        System.out.println("\n--- Attempting to create an invalid triangle (3, 4, 10) ---");
        try {
            Shape badTriangle = new Triangle(3, 4, 10);
            System.out.println("Created: " + badTriangle); // never reached
        } catch (InvalidShapeException ex) {
            System.out.println("Caught InvalidShapeException: " + ex.getMessage());
        }

        // Demonstrate resize() and its validation.
        System.out.println("\n--- Resizing every shape by a factor of 2 ---");
        for (Shape shape : shapes) {
            shape.resize(2);
            System.out.println(shape);
        }

        System.out.println("\n--- Attempting an invalid resize (factor = -1) ---");
        try {
            shapes[0].resize(-1);
        } catch (InvalidShapeException ex) {
            System.out.println("Caught InvalidShapeException: " + ex.getMessage());
        }
    }
}
