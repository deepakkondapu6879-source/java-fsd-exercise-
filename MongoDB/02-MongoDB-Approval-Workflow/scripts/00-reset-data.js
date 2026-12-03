// Drops and reloads the approval_workflow database from data/*.json (Extended JSON).
// Run from the 02-MongoDB-Approval-Workflow folder:
//   mongosh scripts/00-reset-data.js
//   mongosh "mongodb+srv://..." scripts/00-reset-data.js     (Atlas)
const fs = require('fs');
const E = (typeof EJSON !== 'undefined') ? EJSON : require('bson').EJSON;

const database = db.getSiblingDB('approval_workflow');
database.dropDatabase();

const files = {
  users: 'data/users.json',
  requests: 'data/requests.json',
  audit_logs: 'data/audit_logs.json',
  workflow_config: 'data/workflow_config.json',
  counters: 'data/counters.json'
};

for (const [collection, path] of Object.entries(files)) {
  const docs = E.parse(fs.readFileSync(path, 'utf8'));
  database.getCollection(collection).insertMany(docs);
}

print('Loaded approval_workflow:');
for (const name of Object.keys(files)) {
  print('  ' + name + ': ' + database.getCollection(name).countDocuments());
}
