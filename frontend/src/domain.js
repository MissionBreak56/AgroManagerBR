export const EMPTY_DB = () => ({ properties: [], plots: [], crops: [], seasons: [] });

const REQUIRED = {
  properties: ["name"],
  plots: ["name", "propertyId", "area"],
  crops: ["name"],
  seasons: ["name", "propertyId", "cropId", "area", "status"]
};

export function validateRecord(key, data, db) {
  if (!REQUIRED[key]) return "Tipo de registro inválido.";
  for (const field of REQUIRED[key]) {
    if (data[field] === undefined || data[field] === null || String(data[field]).trim() === "") {
      return "Preencha todos os campos obrigatórios.";
    }
  }
  for (const field of ["area", "cycleDays"]) {
    if (data[field] !== "" && data[field] != null && (!Number.isFinite(Number(data[field])) || Number(data[field]) < 0)) {
      return "Área e ciclo devem ser números não negativos.";
    }
  }
  if (key === "plots" && !db.properties.some(item => item.id === data.propertyId)) {
    return "Selecione uma propriedade válida.";
  }
  if (key === "seasons") {
    if (!db.properties.some(item => item.id === data.propertyId)) return "Selecione uma propriedade válida.";
    if (!db.crops.some(item => item.id === data.cropId)) return "Cadastre ou selecione uma cultura válida.";
    if (data.startDate && data.endDate && data.endDate < data.startDate) return "A data final não pode anteceder a inicial.";
  }
  return null;
}

export function deletionBlocker(key, id, db) {
  if (key === "properties" && (db.plots.some(x => x.propertyId === id) || db.seasons.some(x => x.propertyId === id))) {
    return "Não é possível excluir: há talhões ou safras vinculados.";
  }
  if (key === "crops" && db.seasons.some(x => x.cropId === id)) {
    return "Não é possível excluir: há safras vinculadas.";
  }
  return null;
}

export function createRecord(data, id, now) {
  return { id, ...data, createdAt: now, updatedAt: now };
}

export function updateRecord(previous, data, now) {
  return { ...previous, ...data, updatedAt: now };
}
