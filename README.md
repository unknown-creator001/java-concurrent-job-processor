# Concurrent Job Processor

Upper beginner · bounded asynchronous execution, backpressure, Future results, interruption, and safe shutdown.

## Starter branch

Implement the TODOs before consulting the reference. Tests intentionally fail until complete.

## Learning workflow

Use **starter** to implement the commented TODOs independently. **main** is the full reference. Read LEARNING.md and practice each milestone before looking at the solution. The supplied tests compile in starter but intentionally fail until implementation.

Requirements: Java 17+, Maven 3.9 recommended, Git, terminal/IDE.

    git clone https://github.com/unknown-creator001/java-concurrent-job-processor.git
    cd java-concurrent-job-processor
    git switch starter
    git switch -c my-learning

    mvn test
    mvn package
    java -cp target/classes learning.jobs.App

Use mvn verify to run the automated tests and create a build. GitHub Actions verifies main and compiles starter. Commit each completed milestone on your learning branch.

## Boundaries

One process, no durable queue. A job may be lost on process termination; this is not a distributed job runner. Jobs must cooperate with interruption.

Educational use only, synthetic data only. Never deploy tutorial credentials or unauthenticated services to public networks.
