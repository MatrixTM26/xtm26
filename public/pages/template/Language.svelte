<script>
  import { repo } from '../../static/script/data.js'

  let { item } = $props()
</script>

<div class="lift" id={item.id} style="--tone: {item.tone}">
  <section class="sheet">
    <div class="title">
      <h2><i class="{item.icon} fa-fw"></i> {item.name}</h2>
      <a href="{repo}/tree/HEAD/{item.id}">View folder</a>
    </div>
    {#if item.ready}
      <h3>Purpose</h3>
      <p>{item.purpose}</p>
      <h3>Tech stack</h3>
      <ul class="stack">
        {#each item.stack as entry}<li>{entry}</li>{/each}
      </ul>
      <h3>What it does</h3>
      <ul class="features">
        {#each item.features as [icon, title, text]}
          <li><i class={icon}></i><h4>{title}</h4><p>{text}</p></li>
        {/each}
      </ul>
    {:else}
      <p class="muted">This folder is reserved for the {item.name} edition. No code has been published yet.</p>
    {/if}
  </section>
</div>
