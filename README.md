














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