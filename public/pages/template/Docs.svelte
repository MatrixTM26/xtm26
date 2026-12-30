<script>
  const stack = ['OpenJDK 25', 'Maven 3.9+', 'JDK libraries only', 'Properties configuration', 'Native calls']
  const features = [
    ['fa-keyboard', 'Input', 'Prompts, menus and argument parsing.'],
    ['fa-table-cells-large', 'Output', 'Logging, colors, panels, tables and help screens.'],
    ['fa-font', 'Text', 'Width measuring, alignment and ANSI handling.'],
    ['fa-gears', 'System', 'Platform, terminal size and process tools.'],
    ['fa-bolt', 'Signals', 'Key presses, interrupts and window resizing.'],
    ['fa-shield-halved', 'Reliability', 'Central exceptions and configuration loading.']
  ]
</script>

<h2>Documentation</h2>
<article class="sheet">
  <h3>Purpose</h3>
  <p>Give command-line, terminal and system projects one reusable foundation, so common tasks are written once.</p>
  <h3>Tech stack (Java)</h3>
  <ul class="chips">{#each stack as entry}<li>{entry}</li>{/each}</ul>
</article>
<ul class="grid">
  {#each features as [icon, title, text]}
    <li class="card"><i class="fa-solid {icon}"></i><h4>{title}</h4><p>{text}</p></li>
  {/each}
</ul>
