# CICD-1 Lab 9 catalog service
Mockito and MockMVC 

# Running Tests
In IntelliJ, run ProductServiceTest and ProductControllerTest using the green icon beside each class name.
To run the full suite, open the Maven tool window and run Lifecycle > test, or run ./mvnw test (mvnw.cmd test on Windows).
The two new test classes do not need a running server or H2. 
The existing Lab1ApplicationTests starts the full application and uses the H2 file database, so stop any running Catalog instance first.

# Questions 
1. What is the difference between @Mock and @MockitoBean?
@Mock is plain Mockito. It creates a mock object for a unit test with no Spring context.
@MockitoBean puts a Mockito mock into the Spring test context, replacing the real bean, so the controller is given the mock.

2. Why does ProductServiceTest mock two repositories?
ProductService takes both ProductRepository and CategoryRepository in its constructor.
Creating a product looks up the category in one and saves the product with the other.

3. Why would an HTTP 200 assertion alone be insufficient for the minimum-price endpoint?
It only shows the request succeeded.
The body could be empty or wrong, so the test also checks the JSON and verifies the service was called with the right price.

4. Why does the unknown-category test verify that save() is never called?
An exception alone does not prove nothing was saved. The check confirms that an invalid request is rejected before any product reaches the repository.

5. Would these tests detect an incorrect JPQL JOIN in ProductRepository? What type of test would be needed?
No. The repository is mocked, or the whole service is, so the query never runs.
A JPA integration test such as @DataJpaTest, with real data in H2, would be needed.














# CICD-1 Lab 7 catalog service

1. Maven package must run before docker build becuas eit creates the JAR file that Docker needs to copy into the Docker image.
2. Docker Image: A read-only template/package containing everything needed to run an application. Docker Container: A running instance of a Docker image. It executes the application.
3. 8082:8082 maps port 8082 on the Windows host to port 8082 inside the container. EXPOSE 8082 alone does not make the application accessible externally; you need -p 8082:8082 when running the container.
4. A Feign request to localhost may fail because each Docker container has its own network environment. Localhost refers to the container itself, not another container. The service name should be used to communicate between containers.
5. The Catalog Product survived because the database used persistent storage through a Docker volume. An in-memory H2 database would lose its data when the application stops because the data is stored temporarily in memory.

![img.png](img.png)

# CICD Lab 8 catalog services
![img_1.png](img_1.png)

![img_2.png](img_2.png)

![img_3.png](img_3.png)

Questions?
1. Why does the workflow run Maven before building the Docker image?

The Dockerfile only copies a ready-made JAR into the image, so that JAR has to be built first.
Maven compiles the code, runs the tests and packages the JAR. 
Running it first also means a failing build or test stops the workflow before a broken image is pushed to GHCR.

2. Why can the deployment repository run the application without source code?

The Compose file pulls prebuilt images from GHCR, and those images already contain the compiled application and its runtime.
The deployment repo only needs configuration: image names, ports, environment variables and volumes. Nothing has to be compiled or built on the machine running it.

3. Why does Order use catalog rather than localhost?

Inside a container, localhost points to that container itself, not to other containers or the host machine.
Compose puts both services on a shared network where each service name works as a DNS hostname. 
So Order reaches Catalog at http://catalog:8081, using the service name from the Compose file.