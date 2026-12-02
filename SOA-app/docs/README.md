# docs (used by the code)

Only the documents the code relies on stay here:

- `api/`: API contracts and the shared JSON samples (`api/contract-samples/` is read by the contract tests of the
  community and location services).
- `test-data/`: the test data set (`01_wipe_and_seed.sql`, also loaded by the end-to-end tests), its generator and the
  database backup script.

All other documentation (sprint documents, plan, reports, UML, reviews, archive) is in `../../doc-log/`
(see `doc-log/README.md`).
