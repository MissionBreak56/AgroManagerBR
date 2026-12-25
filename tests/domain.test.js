import test from "node:test";
import assert from "node:assert/strict";
import { EMPTY_DB, validateRecord, deletionBlocker, createRecord, updateRecord } from "../frontend/src/domain.js";

const db = () => ({
  ...EMPTY_DB(),
  properties: [{ id: "p1", name: "Fazenda" }],
  crops: [{ id: "c1", name: "Milho" }]
});

test("aceita propriedade válida", () => {
  assert.equal(validateRecord("properties", { name: "Fazenda" }, db()), null);
});

test("rejeita campos obrigatórios ausentes", () => {
  assert.match(validateRecord("properties", { name: " " }, db()), /obrigatórios/);
});

test("rejeita área negativa", () => {
  assert.match(validateRecord("plots", { name: "T1", propertyId: "p1", area: -1 }, db()), /não negativos/);
});

test("rejeita talhão com propriedade inexistente", () => {
  assert.match(validateRecord("plots", { name: "T1", propertyId: "missing", area: 2 }, db()), /propriedade válida/);
});

test("aceita talhão com vínculo válido", () => {
  assert.equal(validateRecord("plots", { name: "T1", propertyId: "p1", area: 2 }, db()), null);
});

test("rejeita safra com cultura inexistente", () => {
  assert.match(validateRecord("seasons", { name: "2026", propertyId: "p1", cropId: "x", area: 2, status: "Ativa" }, db()), /cultura válida/);
});

test("rejeita intervalo de datas invertido", () => {
  assert.match(validateRecord("seasons", { name: "2026", propertyId: "p1", cropId: "c1", area: 2, status: "Ativa", startDate: "2026-10-01", endDate: "2026-09-01" }, db()), /data final/);
});

test("bloqueia exclusão de propriedade vinculada", () => {
  const data = db(); data.plots.push({ id: "t1", propertyId: "p1" });
  assert.match(deletionBlocker("properties", "p1", data), /vinculados/);
});

test("bloqueia exclusão de cultura vinculada", () => {
  const data = db(); data.seasons.push({ id: "s1", cropId: "c1" });
  assert.match(deletionBlocker("crops", "c1", data), /safras vinculadas/);
});

test("permite exclusão sem vínculos", () => {
  assert.equal(deletionBlocker("properties", "p1", db()), null);
});

test("criação e atualização preservam identificador e datas", () => {
  const created = createRecord({ name: "A" }, "id-1", "2026-12-24T00:00:00.000Z");
  const updated = updateRecord(created, { name: "B" }, "2026-12-25T00:00:00.000Z");
  assert.equal(updated.id, "id-1");
  assert.equal(updated.name, "B");
  assert.equal(updated.createdAt, created.createdAt);
  assert.equal(updated.updatedAt, "2026-12-25T00:00:00.000Z");
});

test("rejeita ciclo negativo", () => {
  assert.match(validateRecord("crops", { name: "Milho", cycleDays: -5 }, db()), /não negativos/);
});

test("rejeita safra com propriedade inexistente", () => {
  assert.match(validateRecord("seasons", { name: "2026", propertyId: "x", cropId: "c1", area: 2, status: "Ativa" }, db()), /propriedade válida/);
});
