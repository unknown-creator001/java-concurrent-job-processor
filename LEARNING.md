# Upper beginner — Concurrent job processor

## Study first
A thread is an execution unit with a stack; threads in one process share heap objects. Race conditions occur when compound reads/updates overlap. AtomicInteger protects a simple atomic increment, not arbitrary multi-step rules. ExecutorService manages worker threads; Callable returns results through Future. ArrayBlockingQueue enforces capacity.

## Milestones
1. Draw a pool with one active worker and one queued job. Explain what overload means.
2. Implement submit with type parameter T. Return Future<Result<T>>, capture expected task failures, preserve interruption.
3. Run the saturation test. Latches make the sequence deterministic; do not rely on random sleeps. Explain rejection as backpressure, and why increasing thread count cannot fix all bottlenecks.
4. Implement close: shutdown, bounded await, shutdownNow, cancel queued futures, preserve interrupted flag. Explain cancellation is cooperative.
5. Independent challenges: submit timestamps, cancellation test, record queue wait, bounded retry for safe jobs, compare unsafe counter vs AtomicInteger. Add graceful shutdown timeout configuration.

## Completion gate
- [ ] Explain Runnable versus Callable, Future and generic methods.
- [ ] Demonstrate a saturated queue and successful release.
- [ ] Explain race conditions, atomic updates and interruption.
- [ ] All supplied tests pass; write your own cancellation or stress test.
