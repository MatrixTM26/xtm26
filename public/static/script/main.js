import { mount } from "svelte";
import "@fortawesome/fontawesome-free/css/all.min.css";
import "../styles/theme.css";
import "../styles/layout.css";
import App from "../../pages/App.svelte";

mount(App, { target: document.getElementById("app") });
