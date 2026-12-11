// =========================================================
// RENT OUT PAGE
//   1. New tenant / existing tenant
//   2. Choosing a unit fills its rent
// =========================================================

// ----- 1. New / existing tenant: show only the right fields -----
function showTenantFields() {
    const isNew = document.querySelector("input[name=tenantMode]:checked").value === "new";
    document.getElementById("newTenant").hidden = !isNew;
    document.getElementById("existingTenant").hidden = isNew;
}
document.querySelectorAll("input[name=tenantMode]").forEach(radio => radio.addEventListener("change", showTenantFields));
showTenantFields();

// ----- 2. Unit -> rent -----
const unit = document.getElementById("unit");
unit.addEventListener("change", () => {
    const rent = unit.selectedOptions[0].dataset.rent;
    if (rent) document.getElementById("rent").value = rent;
});

