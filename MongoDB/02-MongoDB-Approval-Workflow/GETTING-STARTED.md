# Exercise 02 – MongoDB (Approval Workflow)

Source material: dk4time/sist-springboot-28, folder `stage-02-mongodb`.

## Folder layout
- `data/` – approval_workflow sample data (users, requests, audit_logs, workflow_config, counters)
- `scripts/00-reset-data.js` – drops and reloads the database
- `docs/` – CRUD basics, cheat sheet, aggregation guide, indexing/explain, transactions
- `exercise/practice.md` – the 15 exercises (E1–E15); save your answers as `exercise/answers-<yourname>.js`
- `bank-practice/` – the Bank database collections and practice guide
- `README.md` – the original lab sheet

Note: the original README also mentions scripts 01–09, basic-practice.md and trainer files. Those were not in the
GitHub folder, so they are not included. The docs/ files contain the same queries to paste into mongosh.

## Run
1. Start MongoDB 7+ and install mongosh.
2. From this folder: `mongosh scripts/00-reset-data.js`
   Expected: users 7, requests 13, audit_logs 61, workflow_config 1, counters 1.
3. Open `mongosh`, then `use approval_workflow`, and follow docs/00-crud-basics.md first.

## Push to GitHub
Copy this folder next to `01-Spring-Boot-User-Management` inside `Java FSD Exercise`, then:
```
git add .
git commit -m "Add exercise 02 - MongoDB approval workflow"
git push
```
