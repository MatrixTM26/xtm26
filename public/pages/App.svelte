<script>
  import Hero from './template/Hero.svelte'
  import Language from './template/Language.svelte'
  import Dock from './template/Dock.svelte'
  import { languages, repo, mail } from '../static/script/data.js'
</script>

<main>
  <Hero />
  {#each languages as item}
    <Language {item} />
  {/each}
  <footer>
    <p>Released under the GNU AGPL v3.</p>
    <p><a href="{repo}/blob/HEAD/LICENSE">License</a> <a href="mailto:{mail}">Contact</a></p>
  </footer>
</main>
<Dock />
