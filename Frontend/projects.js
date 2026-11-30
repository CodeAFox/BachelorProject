import { button, message, node, shell } from "./ui.js";

export function renderProjects(user, onBack) {
  const isManager = user.role === "manager";
  const account = isManager ? "Manager account" : "Employee account";
  const { sidebar, main } = shell("Projects", account, true);

  const nav = node("nav");
  nav.setAttribute("aria-label", "Workspace");
  nav.append(button("Back to Dashboard", onBack));
  sidebar.append(nav);

  main.append(node("p", isManager ? "All projects" : "My assigned projects"));

  const searchLabel = node("label", "Search projects");
  const search = node("input");
  search.type = "search";
  search.id = "project-search";
  search.placeholder = "Enter a project name";
  searchLabel.htmlFor = search.id;
  main.append(searchLabel, search);

  const results = node("section");
  results.setAttribute("aria-label", "Project results");
  main.append(results);

  function showProjects() {
    const query = search.value.trim().toLowerCase();
    const matchingProjects = user.projects.filter((project) =>
      project.name.toLowerCase().includes(query),
    );

    results.replaceChildren();

    if (matchingProjects.length === 0) {
      const text = query
        ? "No projects match your search."
        : "No projects to show.";
      results.append(node("p", text));
      return;
    }

    const wrapper = node("div", undefined, "table-wrap");
    const table = node("table");
    table.setAttribute("aria-label", "Projects");

    const header = table.createTHead().insertRow();
    const columns = [
      "Project",
      isManager ? "Assigned employees" : "Description",
      "Action",
    ];

    for (const column of columns) {
      const heading = node("th", column);
      heading.scope = "col";
      header.append(heading);
    }

    const body = table.createTBody();

    for (const project of matchingProjects) {
      const row = body.insertRow();
      const summary = isManager
        ? project.assignedEmployees
        : project.description;

      row.append(node("td", project.name), node("td", summary || "—"));

      const details = button("View details", () => {
        message(
          project.name,
          project.description || "No description available.",
        );
      });
      details.setAttribute("aria-label", `View details for ${project.name}`);
      row.insertCell().append(details);
    }

    wrapper.append(table);
    results.append(wrapper);
  }

  search.addEventListener("input", showProjects);
  showProjects();
}
