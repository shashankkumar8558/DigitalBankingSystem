so here i'll be writing all the pain points that i encounter and how i delt with it along the way.... there were several concepts that i didn't knew and also i've recently switched to debian so it's more troublesome to fix anything....

--------------- Folder structure pain -----------------------

Trust me guys setting up any project is much much more difficult than writing lines of code, curating all the dependencies and aligning it. it's a tidious task no doubt about it...

let me tell you how this project has been structured .....

parent_folder
|
|---service1
|
|---service2
|
|---service3
|.......
|....
|
|----docker-compose.yml --> this is the parent docker-compose
|
|----pom.xml --> it has the type POM rather than JAR which tells compiler that this is the project that you need to execute and not the JAR one.

each services have their own pom.xml and they contain dependencies , version etc of that project but all the services have JAR type as their packaging...

All the services are actually child projects of parent project so how the relationship has been defined ??!!

it's defined via <parent> </parent> component inside each of the child project's pom.xml we define **groupId** and **artifactId** of the parent and give <relativePath>../pom.xml</relativePath> as the path of the parent project's pom.xml.

------------------------ Development Learning -------------------

1. i didn't have sql or redis or kafka on my local machine and i had never used them before so i was confused like how to do the connection and how to install it in local ?

But then i realized the power of services that runs in containers even though i won't upload it on cloud most probably , but then what's the harm of struggling right now ??!!

2. what the heck is groupId and how is it worth it ??!!

I got to know very soon while i was building this project because i had to make multiple services with their seperate respective db and they all need to by connected

3. lombok -->
   jakarta -->
   hibernate -->
   validation -->

4. ResponseEntity<T> --> this is a class of a Spring that gives full control on Http response so whenever we return from controller we can return status, header and body

status --> http status code

header --> content-type, location, custom header etc..

body --> The actual response of payload (Your DTO, String, etc..)

----> why not just return the object directly ??!! because spring always set the status code as 201 ok, and ResponseEntity give us the flexibility to return whatever we want as a status code, header and body.

5. let's use builder pattern for ResponseEnitity which is just chainanle alternative of the constructor each method returns a BodyBuilder or (HeaderBuilder) so we can chain calls.

6. today i'll learn about jpaRepository and HLD and LLD about this project.

JPARepository<first-paramter : Entity which i'm working with , second-parameter : data type of the primaryKey of the Entity i'm working with>

it gives us the feature of not writing the database query by creating a query on the basis of methods and it's paramter, we can also create our own custom methods that follow certain naming convention and pass paramters which are actually present in Entity and JPA will create that query for us.

Method name = a "sentence" in a restricted grammar (find, get, is, exists, count + By + field names + optional operators like And, Like, GreaterThan, In, Between, etc.)

eg :- findBy<FieldName>, findBy<Field1>And<Field2>, findBy<Field>Like, findBy<Field>GreaterThan, is<...>Exist / existsBy<Field>, get<Field>By<Field>

7. orElseThrow() --> This acts like a Factory, which means that it throws object but only exception objects so for throwing the Exception or Error it need a supplier like new RuntimeError(); and it will throw this Error object orElseThrow(() -> new RuntimeError("message"));

8.what is Hibernate and what is @Transactional and why do we even need these ??!!

Hibernate is just an ORM (Object Relational Mapping) which just translates the Java object to SQL.

@Transactional works via a proxy (a wrapper Spring creates around your class). When you call this.methodB(), you're calling the method directly on the object, skipping the proxy. So methodB's @Transactional is ignored.

Fix: Call it from a different bean, or inject your own bean and call through that.

9. do you know why i've used Volume in docker-compose.yml ??!! --> because i want my data to persist even when the docker service gets down...

because right now it's getting stored in my personel PC .... and yes whenever docker service runs... all the service creates their own container and all the container occupies memory from my local machine and as soon as those services stops .. memory releases...

10. so why i'm using Kafka in this project ??!! one reason is to learn and tunderstand the use case but the another reason is because it decouples the transaction producer to N downstream consumer and provide a durable and replayable event log for audit, and it also absorbs the sudden trafic burst -- while the database remains the only source of truth..

11.
