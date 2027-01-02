# TroubleshootJS Architecture

CircuitJS remains the electrical simulation engine. TroubleshootJS layers its
challenge, board, and instrument behavior around that engine rather than
replacing its electrical results.

The current development contract is Edition 3.0 of [ROADMAP.md](ROADMAP.md).
Historical generators, serialized formats, ID spellings, stage counts and
golden reports are not compatibility obligations. Current solver truth,
physical correspondence, coherent ownership, deterministic inputs, truthful
instruments, valid repair behavior and answer privacy remain required. The
[current task report](CODEX_TASK_REPORT.md) records qualification and limitations;
older evidence packets describe their own historical candidates.

## Shared board layout and difficulty (2027-01-01)

This section is current; older passages below that describe single-face small
boards, per-family EASY/MEDIUM labels or developer-only two-face layouts are history.

One layout rule set serves every playable board. A family declares only parts,
regions, anchors, barriers and trace widths; `asSharedLayout()` supplies the rest:
two-face P07 routing with `MEDIUM_BOARD@1`, a seeded preferred face per net (a cost
preference, so a blocked net still uses the other face), a squeeze that pulls parts
together and crops the outline before routing, and one final edge trim. Placement
uses the row packer. The graph placer is used only when a board declares an
isolation barrier. Connectors stay outermost on their edge, sit level with the
parts they wire to, and groups pack toward their connectors. No rule depends on
part count. The six arrangements are ordered smallest first with a seeded leeway and
the first that routes is kept. That choice, a seeded spread after the squeeze and a
seeded top-to-bottom mirror give seeds their variety. RB56 placement interpretation 16 is the shared one; 1-15 remain saved
private interpretations.

Difficulty is a part-count range: EASY 1-7, MEDIUM 8-16, HARD 17-60. PSYCHOTIC is
not available. `PlayerLaunchRequest.randomBoard` deals a circuit of the chosen
level from one entropy value; the diagnostic proof still gates every board but no
longer chooses its level (assessment version 4). The layout version is 27, the
dependency epoch v31 and the replay epoch `tsj-alpha/8`.

## Audit corrections and current execution boundaries

The native-only PrefixViaFirstRequestStudy evidence adapter reflectively invokes
the existing ActualGeneratorBranchOrderStudy ArmRun for operation1 in a fresh JVM;
the original owner creates/restores its context, candidate and route. It bypasses
the five-arm Study.run without changing that owner or fabricating absent arms.
A bounded one-operation descriptor preserves actual ArmResult receipt/timing/
cleanup fields. A narrow outer reader binds source/bridge/process evidence and
then calls the unchanged operation validator; whole-study parity remains separate.
The [first-request packet](task-evidence/Q100/prefix-via-price-first-request-r1/README.md)
records its limits and rejected native-only price treatment. It changes no Player
capability, electrical model, production route policy, epoch or public admission.

The native capture copy-allowance overlay derives one exact historical
FailureCohortRoutingStudy source with a checked transformer. Each Meter retains
the original default copy ceiling and can carry a smaller effective allowance
into CaptureData before the legacy callback. Callback preflight, ordinary copy
reservation, fingerprint and pad-land guards share that allowance; static
structural bounds and published global limits remain unchanged. The dependent
caller must subtract actual preexisting setup copies and merge the ledgers once
before restoring the default. The [bounded native prerequisite](task-evidence/Q100/native-copy-allowance-r1/README.md)
qualifies this seam only; its full R2 accounting/export integration is separate.
It changes no production electrical or routing owner.

The native shared-budget overlay passes that same producer-start Meter through
an optional SharedOwnerBudget interface to the actual native ArmRun. Group
admission accounts for wrapper, open and live owner credits; actual ordinals
are adopted once before readback. Existing owner checks also query the outer
deadline cooperatively. Null/default constructors and local completion checks
retain their behavior. An unconditional finally clears the guard reference;
the [bounded prerequisite](task-evidence/Q100/native-shared-capture-budget-r1/README.md)
qualifies real private-method guards and explicit clearing, while automatic
execute cleanup and full authored integration remain separate proof boundaries.
This changes no production routing or electrical owner.

The native canary text overlay keeps the ordinary/authenticated ASCII256
formatter and introduces an exact geometryCanonical leaf exception for the
three canary arm paths only. Required map/list types and an absorbing ordinary
path state are shared by charged Java metadata validation and both count/emit
passes; the independent Python policy enforces the same domain. Geometry values
are bounded4096, actual escaping still counts toward3C/R/C, and all native caps
remain unchanged. The checkpoint binds object and Meter identity; the caller
must own the entire unchanged body exclusively through publication. It is not
a deep freeze or content-mutation detector. The [component prerequisite](task-evidence/Q100/native-canary-text-r2/README.md)
qualifies formatter/metadata/transport bytes and limits; typed owner-mode/host
materialization and full D acceptance remain separate. No production owner changes.

The native cohort terminal evidence adapter composes one original capture and
two fresh NULL/OBSERVE arms under one producer-start Meter. Setup, live owner
credits, callbacks, metadata and bounded export share the original limits.
Detached scalar terminal evidence comes from the retired actual search;
NULL has no callback state and OBSERVE retains its matching tuple. Original
identity,246 PAD endpoints, route parity, owner-group census and export copies
are checked independently. Original-copy effects are the bounded effects oracle.
The host authenticates source/class/process/descriptor closure; its canary mode
alone exclusively writes the captured bytes after semantic acceptance and then
rechecks them. The [bounded authored diagnostic](task-evidence/Q100/cohort-terminal-diagnostic-r1/README.md)
qualifies this native evidence path for its exact failing routes, with no
production routing or electrical change. Published source projections are for
review; private pinned dependencies prevent standalone public replay.

The native selected-head overlay derives from the pinned production P07 owner
without editing it. BranchLimitSelectionDiagnostics opts into a ten-int immutable
selection paired with the unchanged BranchSnapshot only at local branch cap.
The source node passed to emission is identity-live and already polled; cap
handling precedes heuristic refresh. Session's existing abort/latch owner handles
callback errors; detached copies preserve mode through a static caller-free
no-op. No live Node or parent chain is exposed. The [bounded native prerequisite](task-evidence/Q100/native-branch-limit-selection-r1/README.md)
qualifies generic injected boundary frames and actual small-route mode parity.
It preserves one Search.advanceOne owner credit, not primitive instruction
accounting. D consumer copying, validation, serialization and shared Meter/wire
integration require their own explicit charges and gates. Production/GWT,
authored capture, physical feasibility and route witness proof are unchanged.

The native D observer/Meter overlay pairs a detached ten-int selected head with
the existing terminal context in one callback operation. TerminalSink opts into
the P selected mode; existing observer rollback restores both selections on
post-commit failure. Shared-Meter preflight admits all43fields and two chunks
before either copy, respecting the adapter's int chunk ceiling. Live release
counters exclude stale calls. The supported selected four-argument observer API
accepts a separate stale-rejection Meter and changes no original state; the
normal sink remains a live-only adapter. The [bounded prerequisite](task-evidence/Q100/native-selection-observer-meter-r1/README.md)
qualifies generic fixtures and exact logical copy/validation charges. That Q
source revision denies main/resultMap; its wire/export acceptance is separate.
Production/GWT and physical or electrical behavior are unchanged.

The [generic native V2 overlay](task-evidence/Q100/native-selected-observation-wire-v2-r1/README.md)
derives that Q observer source and restores only a sealed18-key observation map.
One shared materializer precharges18+33S+10H+18 entries for OBSERVE, or18 for NULL;
four fixed metadata operations stay outside callback charges. Direct DTO writers
avoid transient field arrays. The existing tuple-copy counter now counts both
terminal and head DTOs: D+H chunks,33D+10H fields,69D+V+21H units. No duplicate
mutable head counter is introduced. Selected scalar values keep Java int wrap
and selected-before-refresh semantics; no path witness is inferred.

A canary-only entry validates mode/UUID/pins before Parent/Session/input access.
Three injected P06 frames and three literal callback contexts produce the six
generic states through the existing bounded canonical stdout owner. The new
independent standard-library reader owns strict V2 order/domain/binding/copy
equations, exact canonical bytes and a read-only checked-I/O CLI. Root separately
authenticates sources/classes/tools and returned process receipts before exclusive
artifact materialization; pure semantic validation is not execution authentication.
The generator rejects raw dot/separator aliases before loading; existing pinned
owners retain real-path, identity, reparse and exclusive-output responsibility.
Full authored result/marker/R7/source-bound host integration remains separate;
no production/GWT/Player, electrical, population or physical behavior changes.

The [general observation V2 kernel](task-evidence/Q100/general-observation-consumer-v2-r1/README.md)
owns the independent profile-neutral18/33/10-field semantic rules for both
consumer projections. Checked generation embeds one identical source definition
in each standalone reader; it adds no runtime loader or version resolver. Strict
context shapes are admitted before every state return. Snapshot binding retains
general multi-net order, authenticated tuple pad rows and per-net membership;
the kernel returns an immutable mapping of scalar accounting facts.

The generic wrapper keeps its fixed context/case/parser/I/O/CLI function bytes
and projects pad dictionaries into the general tuple/set view. The full component
wrapper retires V1 observation rules and delegates to the same kernel. Existing
work-phase summation is unchanged because observer totals already include head
copies. Its private absolute dependency default is retired, and its main denies
before argument parsing, host/data access or artifacts. This component acceptance
does not admit full results/markers, aggregate R7 plans or authored host execution;
those callers/protocols require the next coordinated scope. No production,
electrical or Player behavior changes.

The [natural generic routing reference adapter](task-evidence/Q100/natural-generic-routing-reference-r1/README.md)
borrows the actual FailedFirstFixtures templates and calls the shared runFresh
owner with captured=null and explicit GENERIC_ROUTING_REFERENCE_V1 kind. It
returns genuine FreshRun JSON plus actual cleanup, constructor and before/after
source-geometry facts under the existing Meter and publication owners. It does
not invent an OriginalArm or authored capture. The new packet's exact structural
component-string leaf uses the existing4096 geometry allowance; ordinary256 and
all time/unit/copy/export limits remain unchanged.

Its standalone read-only consumer ports the expected-context seam to a frozen
source fixture context, preserving run semantics and the byte-identical pure
conductor validator. The source oracle supplies pad rows, role membership and
requested nets independently of returned layout data; explicit dimensions,
outline, tray and PTH binding supplement copper connectivity/clearance checks.
Natural NO_PATH must carry terminal evidence. This native-only qualification
adds no electrical solver, production policy, Player flow or playable admission.
Full result/marker/R7/source-bound host integration is still separate.

The [source-bound natural-reference host reader](task-evidence/Q100/source-bound-natural-reference-host-r1/README.md)
mechanically combines the pure T consumer and retained owner-call/class-tree
kernel with a current explicit admission adapter. The parent CLI is retired;
only host identifier tokens gain the RH_ prefix. The external context supplies
source/class/tool paths and identities independently of receipts. Expected
compiler/native argv is rebuilt from fixed roles/classpath/source-list bytes.
Published T proof and fixed producer manifest supply independent native/compile
receipt pins; exact nine-file call closure includes the two rootcaller logs.
Source bytes, inventories, class trees, tools and receipts are rechecked after
exclusive output/readback. Lexists guards supplement the inherited cleanup check.

Legacy class metadata keeps its entries/classCount/totalBytes shape; ordinary
class sidecars use the existing files/count/bytes inventory schema. The existing
host owner handles empty receipt streams and the exporter handles nonempty assets
and exclusive writes. Pinned raw CRLF host source is preserved; no old data loader,
version resolver, fabricated original or replacement physical/electrical owner is
added. This finite T-profile host acceptance does not qualify full result/marker/
R7 export integration, authored experiments, Player behavior or playable layouts.

The [generic native R7 reference prerequisite](task-evidence/Q100/native-generic-routing-r7-reference-r1/README.md)
gives the native producer ownership of a result file and one marker. Four closed
Meter boundaries isolate the two real runFresh deltas; setup is the actual first
boundary and metadata is the checked residual. A bound work plan retains result,
work and child-map identities and fills existing numeric slots from prepaid
scalars. The existing file identity, count/write/readback, digest and single-use
publication owners retain the original limits. All three formatter passes share
the same exact typed geometry exception. Actual counter checks follow marker
publication and remain fatal on failure.

The independent consumer preserves T's fixture, routing and copper oracles and
labels byte-length export equations as derived demand. The current host also
binds root-approved sources/classes/tools, independently reconstructed argv and
the actual seven authority receipts plus two wrapper files. A trusted pre-call
freeze and externally pinned raw returned capture precede semantic admission;
no prior published proof is required for this first profile. Native result.json
is separate from the caller receipt. Exclusive accepted result/marker copies and
all consumed inputs are rechecked. The qualified profile covers two ordinary
references and synthetic owner guards; full-D/OriginalArm/H1, authored routing,
electrical/Player behavior and playable100 remain separate boundaries.

The [adopted-owner snapshot component](task-evidence/Q100/adopted-owner-snapshot-r1/README.md)
derives a distinct native-only Study whose main denies all profiles. Its closed
snapshot requires positive prior groups adopted once on the same Meter, while
retaining existing closed-state, identity, clock, copy and token owners. Actual
ArmRun admissions supply prior credits; groupMeasures counts wrapper groups only.
The canary proves lifecycle with synthetic scalar demand and zero capture/
runFresh/Sessions. It emits no result or marker and does not restore full-D, H1
or authored accounting. The generic R7 ledger stays unavailable for adopted use.

The [full-D V2 source-contract checker](task-evidence/Q100/full-d-v2-contract-r1/README.md)
owns read-only validation of named contract metadata against pinned source AST
and Java inventories. It opens no oracle role paths and executes no builder.
The contract separates canonical authored data from current runtime identity,
retains independent prior/P07/observation oracles and the original/two-arm limit,
and explicitly accounts deferred flat-work operations. Its656-byte schema marker
bound is distinct from the722-byte transport ceiling. This checker does not own
data ingest, native assembly or normal admission; those phases remain gated.

The [fixed-role byte reader](task-evidence/Q100/fixed-role-reader-r1/README.md)
owns bounded authentication of the exact20 frozen normal-prior role entries.
It pins metadata, canonical Windows path/ancestor and handle identity, lengths,
SHA and final rereads; it returns bytes without decoding or following manifests.
Its private synthetic seam cannot claim normal admission. The caller owns the
externally frozen private root identities and operational phase transition.
Real normal-role ingest and semantic/native qualification remain gated; this
component is accepted only on synthetic I/O and pinned allowlist metadata.

The [Windows reader handle-kind correction](task-evidence/Q100/reader-handle-mode-r1/README.md)
compares file-kind bits across path/open-handle snapshots, because Windows can
infer executable permission bits from a pathname. Full before/after path mode
and timestamp checks remain exact; other identity/hash/reparse guards remain.
This supports selected SOURCE/tool byte authentication without a second resolver.

The [current context/pure kernel components](task-evidence/Q100/current-context-kernel-r1/README.md)
own structural canonical context validation, deterministic V2 input DATA and the
source-preserving N/P07 semantic closure. Runtime identity remains separate;
dataJson returns a fresh nativeProjection Map. Entry inventory is not total
factory/setup work. Pure-kernel provenance and inverse-prefix AST audit retain
the independent oracles; synthetic fixtures check actual renamed execution.
These components do not authenticate real prior records, admit a normalizer or
enable full-D. The caller's root/phase/source authority and later reconciliation
remain required before real data and the one genuine producer invocation.

The [current full-D pure semantic owner](task-evidence/Q100/current-full-d-kernel-r1/README.md)
composes those pinned dependencies into one self-contained generated module.
Its adapter takes bounded in-memory current context, independent runtime identity
and original/result/marker bytes. It owns strict typed joins, the finite two-arm
oracle, work/cleanup and mandatory original P07 group/PAD and derived export
reconciliation, returning a deeply immutable summary. Descriptor/module/path
authority and legacy consumer/main dispatch are absent. Source composition and
synthetic semantic acceptance do not supply current native host, capture,
same-Meter, prepayment, export or lifecycle authority; those remain separate
gates before the unspent genuine envelope. The adapter template is a generation
input, while the emitted module is the runtime owner.

The [authored flat work-plan overlay](task-evidence/Q100/authored-flat-work-plan-r1/README.md)
replaces W's generic ledger/plan with one44-field native component while retaining
the adopted-only checkpoint and actual shared Meter adapter. Real DTO detachment
and a synthetic scalar canary share the same plan-construction owner. The plan
binds Meter, checkpoint, body and work identities; prepayment precedes freeze
and finalization, and finalization replaces only34 existing numeric slots without
reopening the Meter. Its checked generator pins four Source parents and records
preserved spans. Study dispatch and both export overloads stay denied. Newly
authored fixture/input throw stubs and an interface-only carrier permit fresh
compilation without old input DATA/classes or a replacement Meter. This component
does not port Q assembly, qualify real DTO capture or enable export/host authority.

The [receipt content binding component](task-evidence/Q100/receipt-content-binding-r1/README.md)
owns an initial and one final bounded file hash against supplied original-owner
byte/SHA authority. It binds the actual Meter start, canonical path and every
ancestor identity, preserving creation time and leaf size/modification checks.
Metadata prepays final hash/control demand; the single-use final path performs
no Meter access. Future export must consume it after result readback and before
the export group closes, preserving measured time and result-only fee formulas.
It is a separate qualification owner. Normal native dispatch and full-D
assembly remain disabled; the current export component is qualified below.

The [current V2 canonical codec](task-evidence/Q100/native-v2-codec-r1/README.md)
owns one fused body validation/writing traversal and direct bounded marker output.
It checks the ordered13-root/14-marker contracts, protocol pin, ordinary domain,
key-inclusive visits and exact656-byte marker ceiling. The existing sink owns
body bytes and block admission; callbacks precede data inspections as output
advances. Body/digest stay borrowed under exclusive caller ownership. This owner
changes no producer, export or host dispatch and supplies no deeper semantic or
runtime identity authority; actual file-export integration remains separate.

The [current native V2 export component](task-evidence/Q100/native-v2-export-r1/README.md)
composes the adopted-only snapshot, flat work plan, V2 codec, two-file output
closure and same-Meter publication token. It binds work before finalization and
checks wrapper groups. A three-argument receipt ticket binds the exact operation
path inside the existing prepaid authority control; final content verification
runs after result readback and before export close, inside measured time. Actual
synthetic Windows file tests qualify selected one/two-block outputs and fatal
post-publication checks. Exclusive body ownership, unchanged fees and caps remain;
normal assembly, host/full-D and genuine producer authority are still separate.

The [current V2 input/setup component](task-evidence/Q100/native-v2-input-setup-r1/README.md)
owns the fresh actual-Meter/start check, four-API factory header, source-priced
factory/copy admission and complete ordered native-projection validation. Its
bounded concrete container/domain, alias, uniqueness and binding checks precede
close; only four prepaid counter reads and the existing SetupResult construction
follow. The retained map stays under exclusive caller ownership. Exact synthetic
debit10007/copies478/chunks3 is qualified with the actual shared Meter; injected
factory headers do not authenticate source/class/full-context/PAD truth. Normal
readInput/main/assembly are not migrated by this isolated component. Checked
original attribution, owner hash prepayment, qualifiedPrior construction and
receipt preparation remain separate caller integration work.

The [original prepayment components](task-evidence/Q100/original-prepayment-r1/README.md)
add an authoritative inline9-unit attribution fragment and strict scalar controls
to the current emitted Study. The fragment retains two locals for existing R7
fields; real caller composition remains closed. The actual shared-owner receipt
digest now prepays its bounded byte fee before stream open/hash, reads the exact
expected size with deadline/EOF guards, and returns its existing Digest. A private
prepaid loop supports short/error-stream validation without owning caller streams.
Full-block fees remain; short-read rounding is corrected under the same8MiB/2048
maximum and existing Meter limits. Source emitters preserve all other parent bytes.
Native scalar/real-Windows/stream cases qualify these boundaries, not original
authority, wrapper failure cleanup, full assembly or normal host/lifecycle.

The [qualified-prior metadata component](task-evidence/Q100/qualified-metadata-r1/README.md)
defines the current twelve-field result schema and paired pure codec producer/
validator without changing canonical input or factory bytes. Native
CurrentAssemblyMetadata owns one new top map, borrowing the validated input's
nested prior objects under exclusive caller ownership. It prepays152 actual
units/13 copied entries/two chunks, prepares the existing receipt ticket, then
replaces the existing null body slot. Failure leaves that body unchanged; the
helper returns the existing ticket with metadata open. Current hash authenticity
and absence of aliases elsewhere remain caller/full-body responsibilities.
The Java codec checks ancestor cycles only; repeated acyclic containers need a
separate full-body ownership proof or guard before genuine caller composition.
Actual-Meter synthetic gates qualify construction and ticket preparation only;
normal assembly, R7 composition, whole-result and host/lifecycle remain closed.

The [receipt tuple validator](task-evidence/Q100/qualified-receipt-tuple-r1/README.md)
adds81 prepaid read/control units to the current metadata owner after priorShape
and before its existing copy(12), receipt preparation and body replacement. It
compares path, Integer byte count and receipt/expected/operation SHA identities;
no helper copies or explicit group calls are added. The pure current-Source
transform inserts only this helper and its call, retaining all prior construction
and binding owners. This consistency check does not authenticate a factory or
receipt file, prove exclusive borrowed lifetime or authorize genuine assembly.

The [body ownership guard](task-evidence/Q100/native-body-ownership-r1/README.md)
adds one separately metered identity traversal to the current emitted R7 path,
after work/plan installation and before placeholder accounting and metadata close.
It rejects repeated Map/List references across branches and cycles without cloning
the business tree. Later finalization replaces numbers only. This point-in-time
check depends on exclusive stable caller ownership; it is not a deep freeze or
mutation detector. Existing metadata/R7/export equations retain their meanings,
with guard work included in actual residual metadata. The standalone guard and
synthetic R7 handoff are qualified; R9/direct-export bypasses, current root-body
construction, normal assembly and host/lifecycle remain separate boundaries.

The [current root constructor](task-evidence/Q100/native-root-body-r1/README.md)
adds a package-private factory inside the emitted codec, retaining its existing
header constants and key order as the sole authority. It prepays13 logical entry
copies and one map allocation, borrows four caller-prevalidated child maps, and
leaves qualifiedPrior/work present-null for their later owners. It does not
authenticate headers, traverse children, clone the tree or close the Meter.
Existing serialization still rejects incomplete/invalid staged bodies. Constructor
identity/debit and independent canonical bytes are qualified; complete metadata/R7/
ticket composition, normal assembly and actual host/lifecycle remain separate.

The [synthetic composition canary](task-evidence/Q100/native-composed-metadata-r1/README.md)
now exercises those existing owners on one real Meter without a new production
adapter. Input/setup closes its group; constructor and metadata leave the next
group open for R7's ownership/accounting/snapshot handoff. Setup attribution is
subtracted once from residual metadata. R7 finalization and the prepaid receipt
ticket add no Meter work or reopening after closure. Independent whole-body and
per-group expectations qualify this interaction only. Four generic empty children,
a synthetic cutoff and synthetic prior-group credit prove no genuine arm content,
original receipt authority, current export or normal-host/lifecycle acceptance.

The [actual R7 export composition canary](task-evidence/Q100/native-export-composition-r1/README.md)
extends the same-Meter synthetic interaction through the existing current exporter.
It passes the actual unfinalized R7 plan and unused receipt ticket directly; export
owns both one-shot operations. Independent expected bytes derive from literal
fixture/ledger equations and bounded native clock facts. Result write/readback,
final receipt verification, real group close and exact marker/token admission
qualify this finite lifecycle. Receipt tampering aborts publication with an open
partial Meter, explicitly discarded without inventing a successful close. This
adds no production owner or API, and supplies no semantic child/full-D/genuine
producer or normal-host authority. The stdout capture is test transport only.

The [current result projections](task-evidence/Q100/current-result-projections-r1/README.md)
add a native component owner for cohort and aggregate-cleanup wire maps. Cohort
transfers the current derivation owner's detached lists under exclusive caller
ownership; cleanup derives flags/digest relationships from stable views and
copies the R7-owned scalar. They prepay5/55 units respectively, retain no owner
objects, add no second ordering algorithm or cleanup counter, and do not grant
semantic acceptance to false observations. Component/native/reader boundaries are
qualified; actual cohort/metadata staging and insertion before the R7 ownership/
accounting close remain separate. Normal assembly and genuine capture stay closed.

The [RUN input and pre-body cohort component](task-evidence/Q100/current-run-staging-r1/README.md)
aligns native RUN admission with the shared owner's `orderChanged=true` contract.
`CurrentAssemblyMetadata.cohortBeforeBody` temporarily views a validated prior,
then calls the existing derivation/projection owners for detached cohort lists
before body construction. It costs264units/125copies/64chunks, changes no input
or body, and never replaces receipt-bound qualified metadata. The independent
codec remains the structural oracle; native admission and derivation enforce
their strict semantics. Historical false RUN fixtures are retired for current
native use. R7 cleanup insertion and the normal full-D/host/lifecycle boundaries
remain separate and closed; no genuine envelope or electrical qualification ran.


The [pending cleanup component](task-evidence/Q100/current-cleanup-staging-r1/README.md)
adds explicit `CurrentAssemblyMetadata.pendingCleanupBody` (14/13/1) and
`installCleanup` (67/11/2). The latter preflights the inherited scalar bound,
derives six stable views from the same body, calls the unchanged cleanup projector
and prepays one replacement. It never finishes the meter or rereads durations.
Prior/work/cleanup are explicitly pending; actual codec root checks reject an
unfilled cleanup before byte0. Generic ownership itself permits null. Detached
R7 owns close/snapshot/finalization unchanged, including its admitted-owner-credit
prerequisite and zero-credit post-close rejection. A real native budget credit
in a synthetic fixture is not a genuine owner instance or capture. Testbench
formatting after close gives no production export-accounting proof. Normal
whole-result/full-D/actual-host/lifecycle remain separate and closed.


The [capture-bound body component](task-evidence/Q100/capture-bound-body-r1/README.md)
composes existing cohort and pending-body owners from one capture metadata Map.
It prepays one netIds get/type guard, derives the cohort from that borrowed list,
then retains the identical Map in the body. Its synthetic frame costs279units/
138copies/65chunks, one read/unit above the existing components. Old staging
seams remain independent test owners. This completed-arms API is retired from
current Source; the capture/cohort phases component below owns the sequence.
Stable exclusive input/borrowed lifetime and validated actual DTO semantics are
separate preconditions. It wires no normal producer, host or genuine envelope.

The [capture/cohort phases component](task-evidence/Q100/capture-cohort-phases-r1/README.md)
keeps one raw derivation before the arms and one projection afterward in the
existing CurrentAssemblyMetadata owner. A package-visible static final metadata
association has a private constructor and four private fields: exact SetupMeter,
capture Map, raw Cohort and completed flag. Paid borrows return the same Cohort;
one successful finish uses existing body staging, prepays four replacements,
then clears its own three references and marks completed. Prepare/borrow/finish
cost265/127/64,3/0/0 and31/19/3 on the finite synthetic frame. Failed admission
returns no body and retains OPEN aliases with partial failed Meter. External
borrow lifetime, stable inputs and actual arm count/order remain caller duties.
This is metadata, not receipt authority or wire data. Normal producer, actual
DTO semantics and genuine host/lifecycle execution remain separate and closed.

The [synthetic metadata/R7 composition](task-evidence/Q100/metadata-r7-composition-r1/README.md)
now exercises the existing association/body/cleanup owners and detached R7 plan
together. The fixture uses one explicit real Meter budget-credit lifecycle,
never actual owner work. R7 alone installs work, checks ownership, accounts the
tree, closes/captures/freezes and finalizes34 values once. Finite native checks
bind same body/work identity, actual closed-counter prices and consumed failure
behavior. No production owner, second ledger, normal producer, actual DTO or
genuine host/lifecycle qualification is added.

The [V2 argument prerequisite](task-evidence/Q100/native-v2-arguments-r1/README.md)
migrates the existing held Study.Arguments owner to the V2-only profile and
separate source/wire/context/output roles. It reuses the Windows lexical helper,
then checks NOFOLLOW attributes, exact real-path spelling and emptiness. The
checked Source transition retires the current unused descriptor loader and
constructor adapter and migrates the DTO's metered manifest field read. It keeps
inputsType for captureOriginal and leaves both normal entrypoints throw-only.
Finite JDK8 controls qualify argument/path behavior; they do not authenticate
hash values, check producer-start time, reserve the directory or establish normal
caller/factory/DTO/host authority. Current V2 input/setup retains its owner.

The [runtime input prepayment](task-evidence/Q100/runtime-inputs-prepayment-r1/README.md)
replaces the earlier unmetered Parent.runtimeInputs API with the caller's
SetupMeter argument. It admits structural binding, prepays two controls and four
existing field reads, then reserves/charges four copied references before native
Inputs allocation. A closed-start success costs10units/4copies/1chunk and closes
one wrapper group. Native reserve may join or roll an open group; failed calls
retain partial state, without rollback/refund. All current mapping assertions
migrate to the metered API. Context/expected metadata remain separate, and no
new carrier or ledger is introduced. Finite native tests cover real Meter limits;
normal caller identity/start/order, original/receipt and host authority remain
separate. Both normal entrypoints stay held; no actual owner work is enabled.

The [capture allowance prepayment](task-evidence/Q100/capture-allowance-prepayment-r1/README.md)
keeps the original input SetupResult while admitting the exact subsequent runtime
carrier ledger. Existing begin/merge owners prepay30/32 units and use the same
input+carrier copy base for remaining allowance and restoration. The intervening
owner-result reads prepay5; both control groups close before the next phase.
Carrier4/1 survives the native/independent-reader metadata residual equation.
Actual-Meter synthetic fixtures qualify counter transitions and refusals; positive
actual capture, input/original identity authority and host/lifecycle remain held.
No new ledger/carrier/schema or normal entrypoint is introduced.

The [fixed factory bridge](task-evidence/Q100/static-factory-bridge-r1/README.md)
adds readCurrent inside CurrentV2InputSetup. After fresh18 it prepays one fieldless
facade allocation; four instance callbacks delegate to the fixed generated static
ABI. Existing injected read and readCurrent share the exact prepared body, with
no duplicate validation or map holder. Selected JDK8 no-DATA profiles qualify
typed dispatch, layout and early class-loading/refusal order only. Actual producer
DATA, source/classpath authority, valid input and normal caller remain separate;
both Study entrypoints and genuine execution stay held.

The [laboratory current caller prefix](task-evidence/Q100/current-caller-prefix-r1/README.md)
uses one internally sampled monotonic clock, current Arguments and an exact
Parent/native Meter/wrapper before the fixed input reader. Distinct hash roles and
actual denied-loader controls qualify the prefix to a declared no-DATA refusal.
Its observational fields are test instrumentation. Neither normal Study entrypoint
is activated; trusted caller/source/classpath/input and lifecycle remain separate.

The [current native CODE inventory](task-evidence/Q100/current-native-source-r1/README.md)
owns the exact accepted Study, metadata and canonical-codec baseline and references
the existing current input/projection owners. Older component snapshots retain
their scoped proofs. The five-file selection compiles with the explicit no-DATA
profile; both normal entrypoints remain held. This supplies maintained CODE bytes,
not a new manifest authority or V2 host coordinator.

The [fixed V2 invocation adapter](task-evidence/Q100/current-native-host-r1/README.md)
owns pure six-role Source-list and compiler/native argv construction with bounded
ASCII Windows transport and aggregate process command-line size. Source argfile
quoting is exercised with selected JDK8; normal native argv remains unrun. It
does not own FS identity, upstream handoff, class/tool provenance or admission.
Both Study holds remain while those owners and semantic/lifecycle closure follow.

The [opaque producer Source stager](task-evidence/Q100/current-native-host-r1/STAGING_R1.md)
composes the existing authenticated reader and caller I/O owners for one bounded
unchanged Source copy into a separate native stage directory. The caller writer
can expose its handle-matched readback token without changing default facts;
the stager binds subsequent target reads to that original token. Endpoint overlap,
source and root checks return staging facts only. The caller still owns verified
upstream authority and exclusive endpoint lifetime; these snapshots grant no
normal admission or atomic external-namespace guarantee. Both Study holds remain.

The caller's [original output identity seam](task-evidence/Q100/current-native-host-r1/HANDOFF_R1.md)
retains the attempt/four-output write tokens in memory and checks final closure
against those identities. An optional in-process qualifier flag returns only the
producer Source token inside outputClosure after final checks; default/CLI facts
and pending persisted evidence retain their shape. Current tokenless helper
consumers retain their byte/readback scope. This adds neither a persisted ledger
nor a trusted phase coordinator; real normal-return handoff remains unqualified.

The [native CODE/tool byte observer](task-evidence/Q100/current-native-host-r1/BYTE_FACTS_R2.md)
binds exactly the invocation owner's six Source roles and two native executable
specs through existing neutral reader/observer helpers. It snapshots and validates
specs before reads, then identity-rechecks byte facts. The prior-specific wrapper
is unchanged. Module/spec authentication, class/launch and coordinator authority
remain external; the observer returns no bodies or normal-ready status.
Its [identity continuation seam](task-evidence/Q100/current-native-host-r1/IDENTITY_CONTINUATION_R1.md)
optionally returns the original observer Source/tool identity-token maps for the
trusted caller's later existing recheck. Default facts remain unchanged. These
immutable projected tuples retain no bodies/handles and grant no persisted or
launch authority; caller authentication and exclusive lifetime remain required.
Implementation `17a776513b674b00830e555f59ba96402224834a` (Retain native source and tool observation identities)
normally pushed to origin/codex/q100-physical-feasibility; exact remote SHA verified.
Completion Gmail `1a1ce9981c71ccd7` sent once; this receipt sends no second email.

The [fixed CODE class inventory](task-evidence/Q100/current-native-host-r1/CLASS_INVENTORY_R3.md)
owns declared141/2396 fresh/inherited closure policy for the current flat client
package. Existing reader/I/O helpers own bounded bytes and identities; both
complete name/kind/DATA scans precede reads, with bounded enumeration and final
file/tree rechecks. The sole permitted producer is the pinned NO_DATA class.
Complete metadata, compile/Source/JAR provenance and exclusive lifetime remain
caller-owned. This adds neither normal DATA admission nor a native coordinator.

The [direct-child process contract](task-evidence/Q100/current-native-host-r1/PROCESS_DIRECT_CHILD_R6.md)
exercises the unchanged shared Windows process owner with a pinned CODE-only
kernel witness. It compares argv, image/PID/start identity, streams, exit0/7,
real timeout and cleanup, plus exact malformed-request guards. Selected PS5.1
builtin modules are child-local; old qualifier tool pins remain unchanged.
This recorded default path remains standalone finite evidence with unbounded
capture and direct-child cleanup. Normal transport, full tool closure and genuine
execution remain gated.

The [opt-in byte capture mode](task-evidence/Q100/current-native-host-r1/CAPTURE_R1.md)
extends that same process owner with mandatory explicit per-stream caps and a
typed cancellation token. Private reader lanes retain bounded raw prefixes,
detect the first excess byte, then use the original direct-child stop and log
owners. Cleanup drains/discards under the existing bound; partial evidence is
attempted even on cleanup failure. Typed facts separate observed, retained and
discarded bytes plus operation/cleanup clocks. Final settlement checks prevent
late cancellation/deadline overrun from becoming success. Legacy callers omit
the new options. No native stream policy or descendant authority is established;
the browser-specific suspended/job owner remains the next integration boundary.

The existing native job class now provides a
[creator-owned termination request](task-evidence/Q100/current-native-host-r1/JOB_TERMINATION_R1.md).
Only `CreateNew` grants this authority through its original handle; query-only
`OpenExisting` instances reject it before native calls. A request prevents later
launches on that creator. Completion still requires bounded empty-job and retained
member-handle observations. The child query-only job-lifetime reference and
controller disposal behavior remain intact for recovery. The CODE contract vets
all parent, descendant and console-host identities and an outside sentinel.
Original child-handle transfer, captured native launch and creator-death protection
remain separate boundaries; no browser context or native stream policy is added.

The same class now offers an
[original process-handle lease](task-evidence/Q100/current-native-host-r1/PROCESS_LEASE_R1.md)
through one shared launch core. The creator alone can retain the original handle;
identity is read before resume and ownership transfers after resume. Bounded wait,
signaled exit-code reads and terminal-only disposal use that handle. The creator
job keeps stop authority. Legacy PID-returning launch and recovery semantics stay
intact. The private direct-process stopper likewise uses its original launch
object and start identity, accepting a natural-exit race only after a signaled
handle. Failure cleanup avoids current-PID rediscovery. Durable/adopted process
termination remains separate. The opt-in bounded capture coordinator is described below; no creator-death
guarantee is added.

The same launch core now supports
[captured stdout/stderr leases](task-evidence/Q100/current-native-host-r1/CAPTURED_PIPE_R1.md).
Creator-only capture creates anonymous pipes and read-only NUL stdin, protects
parent read ends and passes an explicit standard-handle list alongside the job
attribute. Redundant child-end parent copies close before resume. Readers and the
original process handle transfer together after resume; partial setup and
pre-resume failure use the original rollback owner. Terminal captured lease
disposal additionally requires both retained read handles closed. The one shared
bounded receive helper primes both managed asynchronous reads and accepts an
exact native lease or direct Process. Caller cleanup separately proves family
closure, terminal readers and job emptiness through the original creator job.
The finite CODE contract qualifies only serial dedicated hosts. Temporary
inheritable handles can leak into an unrelated concurrent inheriting launch;
future coordination must serialize or isolate all relevant creation owners.
Native role budgets and full trusted composition remain separate. Primitive
contract preflight grants no production admission.
Accepted implementation `752598fe62dbd470fbd3fbd278b081cb01f63a2b` is published on
origin/codex/q100-physical-feasibility; its finite evidence and limits remain linked above.

The [opt-in native capture coordinator](task-evidence/Q100/current-native-host-r1/NATIVE_COORDINATOR_R1.md)
extends the existing bounded-process entrypoint with an explicit creator job and
working directory. Mandatory paired caps/token and an empty dedicated caller job
select the same native launch and private byte-reader owners. Default direct
body, native class, readers and stopper remain raw-identical. The caller retains
job lifetime; failure stops only through its creator handle. Completion proves
original-root signal, current-job emptiness, terminal closed readers and closed
lease. It does not attest waits for every historical descendant. Known-member
original-handle tests qualify finite fixtures only. Native DWORD exit bits are
reported with the existing signed Int32 exit semantics and snapshotted before
disposal. Operation/cleanup phases, clocks and bounded failure prefixes remain
distinct. Serial dedicated-host/exclusive-job assumptions and full normal native
preflight, role policy, tool/Source/return and genuine gates stay explicit.
Accepted implementation `0b231496e95b0b3628fa5912c86ba9714a6bc8dc` is published on
origin/codex/q100-physical-feasibility with the linked finite scope and limits.

The [finite native tool-return contract](task-evidence/Q100/current-native-host-r1/NATIVE_TOOL_RETURN_R1.md)
composes the existing creator-job capture entrypoint with a standalone literal
Java CODE fixture. The test caller authenticates module/Source/executable tuples,
owns empty class/source paths and the one-class artifact census, and independently
checks actual returns, ASCII output, tricky argv/cwd and final byte snapshots.
Each call retains its caller job through empty/disposed closure. Test failure
evidence snapshots the bounded result before assertions and retains unproven
caller-job state/object references within the contract host only. Test-only caps
and deadlines establish no production role policy or six-Source/verified-return
authority. Existing process, invocation, Source and class owners stay unchanged;
normal/genuine admission remains gated.
Implementation `350da0cce4efbc2f684f61755ff0e82f863fc59e` (Add native JDK compile and return contract)
normally pushed to origin/codex/q100-physical-feasibility; exact remote SHA verified.
Completion Gmail `1a1ce6aee6bc5b96` sent once; this receipt sends no second email.

The [finite current CODE compile lab](task-evidence/Q100/current-native-host-r1/CURRENT_CODE_COMPILE_R1.md)
composes the existing Source stager/writer, original identity observer, six-Source
recipe, native creator-job capture and fixed class inventory. The test caller
authenticates independent141/2396 CODE rows and known JAR bytes/name sets, binds
the explicit NO_DATA producer's writer token, and rechecks Source/tool identities
around actual compile. The pinned PS bridge only forwards existing invocation
parameters; outer PS host ownership uses its original Popen handle. This is a
finite CODE test, not a normal coordinator/admission or role-cap policy. Verified
normal return, full tool/semantic/lifecycle closure and genuine use remain gated.
Implementation `e7dcb264a36e09cc5ffa16e30ee31664861c8e6c` (Compose current CODE compilation through native containment)
normally pushed to origin/codex/q100-physical-feasibility; exact remote SHA verified.
Completion Gmail `1a1cede273b4173f` sent once; this receipt sends no second email.

The [held current CODE entrypoint lab](task-evidence/Q100/current-native-host-r1/CURRENT_CODE_HELD_MAIN_R1.md)
adds a test-only HeldMain role to the existing PS compile bridge. The default
Compile role retains its 60s recipe; HeldMain pins the selected Java and checks
natural exit1/exact hold trace under test10s/4096B streams through the same native
owner. The Python lab composes existing Source identity/class/JAR/invocation
helpers and checks full fixed class content closure and empty output around the
expected refusal. Both Study throws remain unchanged. Synthetic digest slots and
argv echoes do not establish Java parsing, prior authority or normal admission;
normal role policy, real upstream return and full lifecycle remain separate.

Implementation `4830738cf0468cf7d180b8c118164aad0ac0c23f` (Verify held CODE entrypoint through native containment)
normally pushed to origin/codex/q100-physical-feasibility; exact remote SHA verified.
Completion Gmail `1a1cf103fbd84d7e` sent once; this receipt sends no second email.

The [Source preflight/tool-context boundary](task-evidence/Q100/current-native-host-r1/SOURCE_PREFLIGHT_TOOL_CONTEXT_R1.md)
separates current host identity from fixed historical prior expectations. The
current caller pins the selected PS, checked derived harness and current codec.
The normalizer owns pure validate_prior_tool_facts; its historical authority path
delegates to the same byte-conserved checks. The caller authenticates and invokes
this helper immediately after Source preflight, before prior manifest/journal/
attempt/body work. NativeJava-to-prior-manifest binding remains after decode.
Source-only success does not grant prior qualification or erase the incompatible
tool context. A real historical input authority, normal native role policy and
semantic/receipt/lifecycle closure remain separate.


Implementation `33ec8407dd86652f266101aaac702d6aa4f9daa0` (Separate source preflight from prior tool compatibility)
normally pushed to origin/codex/q100-physical-feasibility; exact remote SHA verified.
Completion Gmail `1a1cf62e522d1efd` sent once; this receipt sends no second email.

The [historical Source tool snapshot inspector](task-evidence/Q100/current-native-host-r1/HISTORICAL_TOOL_SNAPSHOT_R1.md)
is owned by the existing caller. Its pure boundary verifies all three fixed raw
size/hash tuples before decoding config, Source manifest or Source preflight,
then checks ordered facts, document/root bindings and the closed DATA phase.
The API uses the current authenticated reader, retains and rechecks original
tokens/bytes for those metadata files, and rechecks current inputs, roots and an
empty output sink. It follows no path contained in historical metadata and writes
no operational artifact. The default summary and CLI are path-free; strict boolean
in-process detail carries historical declaration paths. The snapshot's origin is
ACCEPTED_SOURCE_PREFLIGHT_ONLY, with receipt binding, prior-run binding, fixed-role
read authorization and prior qualification explicitly false. Current preflight's
eight-Source/five-tool schema, normalizer authority and N66 guard are unchanged.
Current Source/tool observations are compared by byte facts between observations,
not retained tokens; this is neither atomic namespace nor launch authority. Real
prior receipt/run binding and normal activation remain separate closed contracts.

Implementation `2035ecba294d0d49eef81a935607b712693ffbdd` (Inspect authenticated historical Source tool metadata)
normally pushed to origin/codex/q100-physical-feasibility; exact remote SHA verified.
Completion Gmail `1a1cf93983c8ab1c` sent once. This documentation receipt sends no second email.
Final index9 PASS `84b13faa95870bfdd4286109ae6242cd1070588ff2be6d96a43a2864bc55cc4a`.
The first staging attempt refused sparse paths; explicit intended paths were staged
with `--sparse`, without changing checkout rules or Source. No gate was affected.

The [V2 tool-provenance authority](task-evidence/Q100/current-native-host-r1/TOOL_PROVENANCE_R2.md)
keeps current observations and historical expectations separate in the existing
caller/normalizer owners. The exclusive outer schema has currentExecutionToolFacts
{sourceSha256,toolFacts} linked to unchanged currentSourceAuthority, and explicit
historicalToolExpectations. Generic current-row validation proves shape/link only;
the authenticated caller owns observation. Historical process/argument checks use
only expectations, preserving fixed historical pins and Java's separate prior
Source binding. The outer digest covers both fields; V1/toolFacts aliases reject.
The caller requires explicit historical rows and takes detached copies. Its optional
in-process snapshot input validates N67's fixed canonical metadata and false claims,
with exact digest string type. The unchanged N66 guard runs before this input check;
the check precedes manifest/journal/attempt/role work. No CLI activation or permission
follows from a declaration. Source authority remains three-field/acyclic and current
tools stay outside historical canonical context. Actual receipt/run/resource/root/
allowlist and normal activation authority remain separately unqualified.

Implementation `1bf0bc2e12b660865fb414b1de5db1425e46233d` (Separate execution tools from historical receipt expectations)
normally pushed to origin/codex/q100-physical-feasibility; exact remote SHA verified.
Completion Gmail `1a1cfbf1b97cd404` sent once; this documentation receipt sends no second email.
Final index11 PASS `9f9327fedf821ea56502df7c0704a60d6209db8992bdd3644ad7f99940a973da`.

The [historical-input transport](task-evidence/Q100/current-native-host-r1/HISTORICAL_INPUT_TRANSPORT_R1.md)
is owned by the existing caller. The qualifier's API/CLI take three explicit
Source-control paths, retiring the dictionary parameter. Shared helpers read all
three fixed size/hash buffers before decoding and retain tuple records with the
original reader tokens. Inspection keeps its existing Source/root/sink checks;
qualification keeps the N66 guard first, rechecks historical bytes/identity before
attempt/roles and in the final consumed-input check. V2 attempt/evidence/failure
records and the returned disposition bind the fixed snapshot digest. Metadata
tokens remain operation-local; producerSourceToken still describes generated
Java output readback. No generic lease, new reader or permission follows. Current
config/Source8/5, normalizerV2 and journal policy are unchanged. Journal producer/
gate/freshness and actual prior receipt/run/resource/root/allowlist authority remain
separate prerequisites; caller Source identity alone does not prove passed gates.

Implementation `ff817057c278bda679490cdaf68266b410caaaa1` (Authenticate historical input transport through the existing reader)
normally pushed to origin/codex/q100-physical-feasibility; exact remote SHA verified.
Completion Gmail `1a1cff90478a39e5` sent once; this documentation receipt sends no second email.
Final index11 PASS `b19c4f0834747170708473d6af662b2f2a3e5e89c478a9254d008d981d1ebbc1`.




The [current R7 Source emitter](task-evidence/Q100/current-r7-cleanup-source-r1/README.md)
keeps scalar-to-cleanup installation in AuthoredFlatWorkMembers, immediately before
detached-plan delegation. Its current pure derive API authenticates published
baseline code and the authored fragment, strips the one ownership line, replaces
only the capture method and proves byte conservation. The body-ownership CLI
reads four fixed Source inputs through three input roots and uses a fourth
output root. It authenticates all pins
before compiling module bytes, restores the separate ownership insertion and
exclusively writes final Source. Canonical stdout provenance retains pure bytes/
hash/object and all input/output identities. Old W/R/Q current APIs are retired;
normal producer holds and detached/core behavior remain. Source emission and
detached regressions do not prove genuine aggregate execution or full-result
semantics/host/lifecycle; those boundaries remain closed.

The [current arms DTO component](task-evidence/Q100/current-arms-projection-r1/README.md)
adds `CurrentResultProjections.arms` in the same owner. It fixes NULL/OBSERVE
roles, arm field order and outer order, borrows two IDs and six stable maps,
and prepays three allocations/twelve stores (15units/12copies/3chunks).
It does not inspect or authenticate children; later ownership and full-result
validation retain their responsibilities. Existing cohort/cleanup methods stay
byte-identical. Actual producer and lifecycle/authority integration remain closed.

The [original DTO metadata transform](task-evidence/Q100/original-dto-metering-r1/README.md)
adds a pure current-Source splice and authored fragment in original-prepayment-r1.
It reuses r7ReadObject for25 field reads, adds one charged private helper for14
map reads and prepays eight explicit containers; retained baseline/copies total
154units/105entries/twochunks. Capture-ID short-circuit order remains. Strict
byte pins, bounded stable-file reads, exclusive output and close/readback precede
canonical provenance. Other Source and older attribution/receipt owners stay
unchanged. Source conservation and synthetic Meter fixtures do not prove positive
original DTO execution or enable normal producer/host authority and lifetime.

The [arm metadata read transform](task-evidence/Q100/current-arm-read-metering-r1/README.md)
keeps execute/validation/held-R9 extraction in the current Study. It reuses the
qualified field/map adapters, adds one charged list getter and prepays the stable
list iteration bound before its original comparison loop. Deferred Guard bodies,
selectedHead's charge, read order and duplicate state inspections stay intact.
The pure byte-pinned splice authenticates its published IO owner before private
execution and preserves exclusive close/readback-before-provenance. Synthetic
metadata qualification does not enable the producer or certify owner provenance,
whole-result semantics, host authority or lifetime.

The [current body correlation transform](task-evidence/Q100/current-body-correlations-r1/README.md)
pins the current Study and constructor-equipped codec, adds writeCorrelatedBody
and migrates exactly three exporter calls. Existing header validation precedes
bounded sink-admitted context/prior, arm-role and cleanup/work checks; existing
canonical traversal follows them. Mismatches emit no bytes. The lower writeBody
API retains its transport contract and independent wide/domain/marker oracles.
No Meter/copy/group ownership changes; the pure Source API owns no I/O or producer.
Real count-sink equivalence and synthetic metadata checks do not establish whole
body semantics, receipt/factory authority, exclusive lifetime or genuine export.

The [restoration preflight extension](task-evidence/Q100/cleanup-restoration-r1/README.md)
keeps the current codec entry and appends five Boolean observations using cached
arm/cleanup maps. It checks copied-capture equality and the three-source AND
before encoding. Eight gets and their controls add25 sink hooks, with no native
Meter/group/copy/byte operation. The lower transport suffix is conserved. Current
higher-level Java/Python fixtures migrate to existing producer fields; lower
independent byte oracles and prior frozen snapshots remain. Metadata agreement
does not certify actual restoration, complete semantics or caller lifetime.

The [ownership summary extension](task-evidence/Q100/ownership-summary-r1/README.md)
reuses the current maps and parameterizes the private Boolean reader. Fourteen
strict Boolean leaves validate the copied capture owner-release flag and each
five-flag arm alias summary before encoding, after prior restoration checks.
It adds53 sink hooks per pass (total106/34 gets), with no Meter/group/copy/byte
operation. Lower transport bytes and independent oracles are conserved. Current
higher fixtures migrate; previous snapshots remain. Agreement does not prove
actual release, complete semantics, caller authority or borrowed lifetime.

The [geometry summary extension](task-evidence/Q100/geometry-summary-r1/README.md)
checks five equalities among six recorded strings after ownership preflight. One
private reader reuses BODY_STRING_LIMIT256, with existing Map/Boolean owners.
The33 added hooks per pass (total139/42 gets) add no Meter/group/copy/byte work.
Lower transport bytes are conserved and current higher fixtures migrate. This
is bounded metadata agreement; SHA shape, actual geometry and full DTO validity
are not proven. Ordinary formatting still validates printable ASCII afterward
and may reject unrelated domain failures after output has begun.

The [copy-effects summary extension](task-evidence/Q100/copy-effects-summary-r1/README.md)
reuses geometryTemplate and cleanup, parameterizes the existing private String
reader, and preserves all six geometry errors. Two bounded strings and a strict
Boolean must agree, with fixed ORIGINAL_CAPTURE_COPY_ONLY scope. It adds13 hooks
per pass (total152/46 gets), with no Meter/group/copy/byte work. Lower transport
bytes are conserved and current higher fixtures migrate. This is recorded
metadata agreement; actual effects, SHA shape, full DTO validity and authority/
lifetime remain unqualified. The ordinary formatter still owns later ASCII checks.

The [nested cleanup schema check](task-evidence/Q100/cleanup-schema-r1/README.md)
adds one late read and the existing fixedString guard for the producer version
tag before encoding. It adds2 hooks per pass (total154/47 gets), without new
helper/API/Map guard or Meter/group/copy/byte work. All prior bytes and error
precedence are conserved; current higher fixtures migrate. This discriminates
the nested version only, not full shape/cardinality, semantics or authority.

The [cohort projection check](task-evidence/Q100/cohort-projection-r1/README.md)
owns the finite two-key projection shape, two-ID pair, unique60-ID request vector
with pair prefix, and prior-disposition relationships. It borrows existing Lists
under stable caller ownership, prepays controlled observations and uses bounded
duplicate comparisons. It adds3898 hooks/pass (4052 total,59 Map gets), without
new Map/List allocation, copy, Meter, group or byte work. All earlier behavior
and lower transport remain conserved. This is not full result validation or actual host acceptance.

The [complete arm projection check](task-evidence/Q100/arm-projection-r1/README.md)
owns the ordered2-entry arm envelope and two ordered5-entry arm Maps, String IDs
and nested run/observation Map types. It reuses existing borrowed Maps/guards and
retains earlier error precedence. It adds68 hooks (4120 total) and6 gets (65 total),
without explicit Map/List/copy/Meter/group/byte work. Empty/equal IDs and empty
Maps remain valid; nested contents, actual owners and full DTO are not qualified.

The [complete cleanup projection check](task-evidence/Q100/cleanup-projection-r1/README.md)
owns the producer's exact ordered ten-key outer cleanup map. All field values and
earlier errors retain existing owners; a late prepaid census adds42 hooks (4162
total), no gets (65 Map/1897 List totals) or explicit collection/copy/Meter/group/
byte work. Current fixtures follow producer order. This proves shape and metadata
correlations, not actual cleanup truth, full DTO, authority or borrowed lifetime.

The [qualified-prior envelope check](task-evidence/Q100/prior-envelope-r1/README.md)
owns the assembly wrapper's twelve-key order and fixed schema, reusing the schema
owner constant and existing prior Map. A late prepaid census plus schema-entry
check adds52 hooks (4214 total), no gets (65 Map/1897 List totals) or explicit
collection/copy/Meter/group/byte work. Context/trial and earlier errors retain
precedence. Copied values rely on validated unchanged setup; wrapper acceptance
does not qualify their types, receipt contents, authority or actual preparation.

The [pure prior normalizer](task-evidence/Q100/normal-prior-normalizer-r1/README.md)
owns fixed-role byte authentication before decode and historical metadata,
receipt, P07/PAD, N-run/work and qualification reconciliation. It constructs the
canonical context from independently checked prior representations. The current
SOURCE authority remains an exact, detached three-field external value; it is
never part of historical context. This pure API receives trusted source-bound
callbacks and observed caller facts. The caller must authenticate their actual
source/provenance, tool/module link, roots and resource observations before
claiming real prior acceptance. Synthetic component gates do not enable DATA
access, current native execution or playable layouts.

The [observed caller-facts adapter](task-evidence/Q100/normal-prior-observer-r1/README.md)
uses an explicitly source-bound current reader for named SOURCE/tool bytes,
exact shallow resource closure and rechecked absence. It binds the harness's
selected module path, rejects reparse/escape/change/error and emits actual
observation evidence. It has no module/path discovery or manifest following.
Observations are not atomic; caller provenance, root authority, phase gating
and final reconciliation remain separate. It cannot open a normal DATA phase.

The [shared ancestor identity policy](task-evidence/Q100/ancestor-identity-r1/README.md)
is owned by the fixed reader. Raw snapshots/tokens remain available; comparison
projects stable ancestor path/device/fileId/full-mode/attributes while preserving
complete leaf metadata and handle identities. The observer consumes those bound
helpers for byte and resource checks and emits tagged v2 internal evidence;
external resourceFacts keys are unchanged. Unrelated ancestor clocks do not
become file changes; content, actual identity, reparse and closure guards remain.
Finite observations are not atomic. Caller migration and DATA authority are separate.

The [bounded normal-prior caller](task-evidence/Q100/normal-prior-caller-gate-r1/README.md)
owns explicit current SOURCE/tool/provenance authentication, the acyclic SOURCE
manifest, stable N/D/scratch/output-root authority and the external phase journal.
Preflight reads only SOURCE and root metadata. Qualify requires the journal before
its exclusive attempt marker and fixed20 read; it delegates byte/resource identity
to the qualified reader/observer and semantic reconciliation to the pure normalizer.
Bounded output readback, final input rereads and exact five-file closure precede
the completed CLI PASS. Persisted evidence remains pending at write time; final
authority is the completed receipt. Actual prior qualification remains separate.

The [Source gate journal consumer](task-evidence/Q100/current-native-host-r1/JOURNAL_CONSUMER_R1.md)
owns V2 receipt structure and current caller/test/Python/result bindings. Root's
whole-journal digest is external approval; producer/result hashes do not prove a
process ran. The contract validator is non-admitting. The operational journal
wrapper unconditionally rejects until the external producer and original launch,
result and cleanup boundary are qualified, independently of the unchanged N66
guard. V1's arbitrary caller-gate scalar is retired. No new IO, config field,
token, ledger or age window is introduced. Actual producer/admission is separate.

The [direct Source process boundary](task-evidence/Q100/current-native-host-r1/DIRECT_SOURCE_PROCESS_R1.md)
reuses the existing bounded Process owner, with opt-in original-handle image
identity and unchanged unopted/native results. PythonSource explicitly uses that
direct backend for nonspawning Source, with bounded streams and scoped cwd/reader
environment restoration. It does not claim atomic-job or descendant closure;
Compile/Held retain native jobs. A process PASS is not a gate/admission PASS.
The full config/Source/root/token/exact-case producer remains separate and the
N66, journal producer and Study holds remain closed. Historical tool pins remain.

The [qualification console parser](task-evidence/Q100/normalizer-console-framing-r1/README.md)
uses the existing pure console JSON adapter for the fixed812-byte qualification
summary. One LF or CRLF terminates that console record; the separate JSONL owner
still requires LF. Role byte authentication, exact summary schema/hash/value and
historical elapsed bindings precede context acceptance. This framing correction
and caller pin migration do not establish actual prior or native acceptance.

The [native prior marker adapter](task-evidence/Q100/normalizer-native-marker-r1/README.md)
reconciles all ten pinned console fields after prior-result work validation.
Result hash/length, final export chunk charges, total groups/units, maxima and
elapsed/cutoff bindings preserve the original independent marker oracle. The
obsolete four-field check is retired. Pure reference and authenticated marker
component checks alone do not establish full prior or native acceptance.

The [normal observation adapter](task-evidence/Q100/normalizer-observation-contract-r1/README.md)
owns the pinned17-field metadata boundary. Finite float timings join authenticated
host facts, and historical three-field artifact rows join independently pinned
canonical rows. Canonical four-field context rows remain unchanged. Strict
types, denial/cleanup metadata and receipt/count/cohort joins precede context
construction; component checks alone do not accept a complete prior.

The [qualified normal-prior DATA boundary](task-evidence/Q100/actual-normal-prior-input-r1/README.md)
authenticates fixed20 inputs under external pre-read authority and materializes
canonical context, projection and current Java factory DATA. Final rereads and
exact closure make the completed CLI receipt authoritative; persisted evidence
remains pending at its earlier write point. The JDK8 DATA factory checks the four
current methods, projection bytes, seed strings and fresh containers. It constructs
no graph or Session and establishes neither native Meter charges nor full-D/H1.

The standalone native-evidence audit_trace.py consumes only the two pinned
authored receipts and their accepted qualification. It preserves ordered branch
identities, independently reconciles expansion accounting and separates metric,
geometry-digest and identity divergence. Digest semantics come from the unchanged
geometry serializer; no search-state or feasible-path equality is inferred.
Its [finite trace audit](task-evidence/Q100/prefix-via-price-trace-r1/README.md)
reuses source-closed native evidence without changing routing or electrical owners.

CanonicalPrefixCaptureStudy extends that native-only evidence path through an
optional operation1 observer argument in ArmRun. The existing generator capture
seam constructs immutable snapshots inside measured P07 work; a package-private
diagnostics bridge shares the original graph serializer. Completed evidence reads
the existing immutable RequestObservation.context after live owner cleanup, then
drops snapshot/buffer references. The bounded sidecar has its own protocol and
does not fabricate Publisher operation4 records. The strict reader preserves
ordered routing semantics while validating actual capture work/groups separately;
an independent directed planar BFS checks zero-VIA connectivity at H48.
The [canonical capture packet](task-evidence/Q100/canonical-prefix-capture-r1/README.md)
accepts only that exact private prefix diagnosis. Production routing, electrical
owners, epochs, Player capabilities and supported admission remain unchanged.

CanonicalPrefixBlockerInspector uses an optional native TerminalPrefixInspector
callback on actual terminal branch receipts. The existing owner still controls
candidate, search, context and cleanup; a final callback reports actual release.
The inspector borrows source references only during the callback, clones its
reference wrapper and probes separate bounded Router copies. Untouched pristine
copies, effect hashes and geometry hashes prove live state unchanged. Its bounded
sidecar reports exact query congestion/conflict deltas and structured prefix rows;
the independent reader rederives the directed cut, reconstructs geometry and
reconciles real net-neighbor arithmetic. A deliberate exception verifies owner/
context cleanup and dropped temporary references. Host path canonicalization and
within-API file metadata stability bind actual Windows processes without changing
production routing or electrical owners. The [finite attribution packet](task-evidence/Q100/canonical-prefix-blockers-r1/README.md)
records acceptance and limits; rejection-stage diagnosis remains separate.

CanonicalPrefixStageStudy composes the unchanged P5 blocker inspector with a
native-only stage inspector. A surgical native PcbNetRouter source overlay calls
a passive observer at the original endpoint short-circuit returns, evaluating each
predicate once in original order. The bounds/endpoint loop remains byte-identical.
The observer attaches only to the inspector's already-compared disposable query
copy, never live/pristine owners, and is not copied into other routers. Actual
end/reached order and early success define emitted events; finally blocks detach
and release references, including deliberate first-callback failure. The strict
reader binds the exact source/overlay transform and real P5 parent chain, retains
independent graph/cut/map/geometry oracles and compares NULL/OBSERVE route semantics.
This [finite stage packet](task-evidence/Q100/canonical-prefix-rejection-stages-r1/README.md)
changes no production owner, routing rule, electrical behavior, epoch or admission.

The standalone cut-sensitivity adapter consumes that genuine qualified capture
and opens only explicitly selected outgoing planar bits in disposable graph
variants. The immutable base and all other fields remain unchanged. Shared
unchanged payload lists are checked after codec calls; each variant becomes the
existing exact immutable graph type before analysis. A bounded BFS and the
unchanged minimum-VIA oracle run sequentially; an independent consumer rebuilds
the masks and checks full directed closure with DFS. Offline groups and copies
are measured separately from new native P07 work, which remains zero. The host
binds both original/current source inventories, actual selected processes and
cleanup through proven exit. Existing Windows parent text framing is parsed
locally while raw receipts and copied streams retain their exact bytes. The
[finite sensitivity packet](task-evidence/Q100/canonical-cut-sensitivity-r1/README.md)
answers only the four frozen mask-opening hypotheses; it changes no physical or
electrical owner, routing policy, model epoch or Player admission.

CanonicalGeometricPrefixStudy composes the unchanged P5/P6 terminal inspectors
with a third native inspector owning separate bounded disposable query copies.
The frozen Router/rules overlay observes original short-circuit guards once in
their existing order; NULL/OBSERVE results, source effects and geometry retain
parity. Its reader authenticates cached parent modules, reconstructs identities
from validated P6/cut/facts/direction sources, and validates every actual native
process receipt before the complete role census. The old callback exception uses P6's
unchanged inner semantic kernel with a local descriptor derived from the real
marker and selected process wall; no old host/index/receipt is synthesized.
The new fine-first exception precedes graph selection, so measured immutable
terminal-prefix proof binds it to the completed NULL graph without claiming a
second capture or a completed request summary. The strict outer keeps source,
transport, work, file and cleanup boundaries separate. Its source-authenticated
semantic harness preserves native reason-row bytes and tests twelve explicit
mutations. The [finite P8 packet](task-evidence/Q100/canonical-geometric-prefix-study-r1/README.md)
qualifies14 first-guard observations only, with no production owner, electrical
model, routing policy, epoch or admission change.

CanonicalReservationProvenanceStudy adds a native-only decorator to that existing
P8 observer on an already-compared disposable query. One detached 246-pad snapshot
preserves raw geometry, prepared corridors and the actual nullable reservation;
NULL has no capture and the contained TAP sentinel discards its DTO. The P9 adapter
supplies authenticated current invocation metadata to the genuine P8 ancestry and
uses its unchanged inner semantic kernels with actual payload byte objects.
The independent consumer rederives the one slot and exposes only contributor
counts/digests, preserving original22/selected14 proofs and cross-mode parity.
Complete measured work intervals and separate cleanup retain the existing caps.
The [P9 packet](task-evidence/Q100/canonical-reservation-provenance-r1/README.md)
qualifies one cache cell's provenance; production routing/electrical owners,
model epochs, Player capabilities and admission remain unchanged.

The native-only CopperFreeBranchStudy authenticates that same actual operation1
terminal callback, detaches its unrouted placement and invokes a fresh normal P07
Search for the same directed first branch. It retains every pad/domain/courtyard
constraint and stops at the first Publisher completion. The consumer authenticates
the existing input auditor, exact compiler/class closure and genuine v6 receipt
semantic API, then independently reconstructs the new branch geometry. Global
receipt ordinal and pass-local lineage are distinct identities. Original two-layer,
quality and conductor owners validate the partial route; the full routing-geometry
API includes all-net continuity and remains a later whole-board admission gate.
Literal controls separately exercise that full API and cleanup with an installed
Search/BranchSearch. The [finite branch packet](task-evidence/Q100/copper-free-branch-r1/README.md)
changes no production owner, routing rule, epoch, electrical behavior or admission.

InitialOutletStudy reuses that genuine operation1 capture for an all-net local
metric on dedicated copper-free Router faces. It invokes the unchanged normal
first-pair selector and planar permission predicates in both endpoint directions;
it advances no branch and publishes no copper. Both layout copies are prebounded
and charged, and hashing, net enumeration, query and export phases retain the
original work limits. The consumer derives every pair from the complete PAD
census, cross-checks observed branches when present, and independently conserves
GROUP steps and JSON tree/export units. A failed prefix need not have visited all
nets. The [finite outlet packet](task-evidence/Q100/initial-outlets-r1/README.md)
records a uniform score across56 paired nets, so this metric selects no ordering.
Production routing, electrical owners, epochs and admission remain unchanged.

FailedFirstRoutingStudy composes the genuine operation1 callback, capturing the
actual Search vector, prior promotion, next-net cursor and request settings.
After the original owner releases/restores its context, two fresh actual
Sessions compute the same pass2 order at a verified pre-net boundary. The
control preserves it; the trial stable-moves only the observed failed net.
Each uses fresh budget0 and the original limits, then advances its own real
Search/Publisher rejection path. Full-layout finalizers are not run for these
failed arms. Pass3 rejects without a fallback. Owner
completion and a complete returned layout are distinct. This native-only
adapter does not adopt budget-reset behavior in the production generator.

The strict consumer binds source/class/process/data identity, genuine P07
records, ordered traversal, explicit wrapper polling and owner-work counters,
copy/hash/export bounds and cleanup. It derives cursor semantics from
currentNet=nets.get(netIndex++). A new independent layer-aware conductor check
validates complete output mapping/connectivity/widths; native routing geometry
remains the obstacle/finalizer authority. The [finite paired packet](task-evidence/Q100/failed-first-ordering-r1/README.md)
records two NO_PATH outcomes and selects no treatment. CircuitJS electrical
owners, production routing, Player capabilities, epochs and admission stay as
recorded before this diagnostic.

FailureCohortRoutingStudy extends the same private actual-owner path with an
A-front control and one stable first-observed `[A,B]` cohort trial. It borrows
the real Search across one advance call, detaches its terminal net/cursor when
the owner clears it, and binds promotion, reason, traversal and reference release.
The independent consumer distinguishes that transition from the following
finishRejected call. Fixed observation work and terminal evidence are charged
separately; lastWork is read once on normal return or exception. Non-NO_PATH
control skips retain any proven failed ID and cannot authorize another Session.
The [finite cohort packet](task-evidence/Q100/failure-cohort-ordering-r1/README.md)
records NO_PATH versus a branch-search cap, without a returned layout or adopted
treatment. Production routing, solver, Player, epochs and admission are unchanged.

CirSim owns reduced nonlinear matrix ordering at the end of simplification,
before its original matrix/right-side backups. Since 2026-11-13 it is opt-in
(`CirSim.reducedOrderingEnabled`, default off): on RB56 it let one fault proof
stall a solver unit past the 5 s generation limit, and only the parked Q100
pilot needed it. Retried for RB56 on 2026-12-28: exact seed
`-8360266000248569150` again ran past the time limit with ordering on and
prepared in 20 s with it off, so it stays off. Normal boards use the unordered LU path again; the runtime
checks enable it explicitly on their own fixtures and private parent proof.
Nothing else sets the flag, so reopening the Q100 pilot must opt in. ReducedMatrixOrdering derives a
deterministic greedy minimum-degree permutation from the undirected union of the
static off-diagonal pattern. It permutes rows, columns and the right side together
and inverse-remaps fresh RowInfo coordinates. Physical node/terminal identities,
constants, flags, CircuitJS models, stamping, LU and convergence remain unchanged.
The production path admits only matrices of size16..128 with finite entries/right
side bounded by1e100 and complete valid maps; unsupported inputs retain the old
path. Replacement arrays and result allocation precede the map commit. There is
no retained ordering cache or seed/fault-specific policy. Original backups use
the ordered coordinates for subsequent iterations. Fresh analysis RowInfo objects
preserve private-snapshot parent restoration. The internal comparison flag is
used only by native/Developer fixtures, with no Player query or UI control.
Dependency interpretation v27 identified the changed floating-point solve order
(v29 identifies its removal from normal boards);
model dump input epoch v7 remains. The [finite qualification packet](task-evidence/A07/reduced-matrix-ordering-r1/README.md)
records electrical, mapping, reset, parent restoration, privacy and regression
evidence without granting playable100 or renewed30-root admission.

A07SolverDeveloperVerifier owns the exact TSJ-A07-SOLVER-2 developer report.
Its26 runtime cases include the three existing settlement contracts for repeated
idle work, pending analysis and an active queued DC measurement. The browser
consumer requires every named case once with PASS and preserves the existing
physics, type, timing and cleanup predicates. The independent report fixture
rejects V1 and missing, failed, duplicate or unexpected cases. The host retains
failed A07 reports/events and measures its120s cleanup through the same resource
owner. This protocol boundary changes no CircuitJS numerical behavior or Player
capability; qualification remains scoped by the roadmap.

The A03 host owns successor navigation on its verified loopback preview. It binds
one expected beforeunload response to the pending request, socket, previous
completed URL, run, route and deadline. A bounded two-response state retains the
navigation result and dialog acknowledgement in either order; readiness requires
the exact destination URL. Authorization clears in finally, and failure reports
retain fresh reports or null alongside bounded route/event diagnostics. Browser,
preview and lease teardown remain with VerifierIsolation; this host behavior
does not change application unsaved state or electrical behavior.

VerifierIsolation owns fresh parent-process observations for bound-receipt
shutdown. Its protected-helper census and post-close late-child proof use a
fresh complete native Toolhelp child set with one retained handle binding each
child's native identity. Empty sets need no per-parent CIM query. Nonempty sets
require a direct fresh CIM parent observation with equal PID sets and exact
PID/parent/name/command-line/creation correlation. CIM supplies its original path
spelling and other authority fields; the independent initial-snapshot and later
current-ID CIM comparisons stay exact. Separate native100ns ticks must exactly
match the retained process start, with the original9-tick CIM precision check.
Every retained parent is freshly queried after close; any child, set/field/query
disagreement or native disposal error fails closed. Other parent-query callers
retain their existing owner. Interop warms
during session setup; observations, natural-exit, containment, journal, listener
and profile proofs remain inside the unchanged shutdown and cleanup budgets.

VerifierIsolation's retained browser recovery accepts either the original
ownerless one-CDP form or one bound, close-unattempted CDP session beside one
fully terminal run-owned preview. The preview form preserves and validates the
complete preview lease/server history, including a canonical lowercase GUID-N
preview lease ID and claim path, the terminal lease/server proof, and fresh
original-process and listener absence at admission, after claim, before close
intent, and immediately before journaling a close attempt. Recovery authority is
scoped to that exact run, preview and CDP session; active or caller-owned previews,
extra leases/sessions and malformed preview records fail before resource
mutation. Existing root, process, listener, job, natural-exit, claim and profile
proofs and cleanup ordering remain in force; the 15-second shutdown and 120-second
aggregate cleanup limits and legacy ownerless recovery are unchanged.

VerifierIsolation also owns the Windows IP Helper TCP-table adapter used by the
500 ms lease proof. It compiles interop metadata during run-context setup without
querying the network tables. Each proof reads fresh IPv4 and IPv6 owner-PID
listener tables, with bounded allocations, row counts and retries, and frees
native buffers and the trusted System32 library handle on every path. Both
families must complete before an empty result can establish absence. Native
rows still cross the existing process-start, CIM, owner and opaque HTTP.sys
authorization boundaries; PID 4 remains a transport owner with no invented
process-start identity. Only explicit unsupported API cases use the retained
fallback under the same monotonic deadline.

The ordinary listener route remains Get-NetTCPConnection first. Its netstat
fallback uses one bounded `-ano` query covering both TCP families. The parser
validates and ignores unconnected or connected UDP rows, keeps UDP out of TCP
records and completeness evidence, and canonicalizes bracketed IPv6 TCP
addresses before identity comparison. Unknown, malformed or incomplete output
still fails closed. The maintained native-listener contracts exercise literal
Windows ABI/decoder expectations and parser/provider boundaries; real socket and
preview qualification is recorded separately in the task report.

A separate active-preview recovery entrypoint admits one still-active, verified
run-owned preview and one bound, close-unattempted browser session from the same
positively absent launch parent. It validates the complete manifest and both
canonical claim records, acquires their exact named mutexes in deterministic
order, and binds distinct in-memory preview authority to the exact context,
leases, current recovery process and locks. The original parent start tuple is
preserved issuer lineage; absence is freshly proved without claiming to reread
an exited parent's start time. Before stopping the preview, its real process
handle, native/CIM identity, executable, parent and command markers are freshly
checked. The bound lease and fresh HTTP.sys proof own live listener evidence;
the server's listener-inspection cleanup flag remains false until cleanup.
Normal preview cleanup must establish terminal process, listener and claim
proofs before the existing bound-receipt parent-exit Browser.close lane can run.
Normal final run cleanup and lock disposal complete the same single 120-second
acceptance clock. The existing 500 ms ownership proof and 15-second browser
shutdown limits remain. Preflight failures release only this attempt's locks;
later failures preserve the actual partial journal. The default retained browser
entrypoint still rejects active previews.

RB56's registered staged capability supplies normal MEDIUM requests as well as
private exact qualification requests. The two authorities are independent of the
catalog enablement flag. Private session adoption checks the exact private
request, current issued publication receipt, physical owner and cold diagnostic
proof before attaching a session. Public replay parsing still rejects private
identities. The Developer qualifier can exercise normal cold candidate search
with its shared budget and export complete candidate/proof lineage; it grants
no additional player authority. Current qualification status lives in the roadmap.
An opt-in normal Developer diagnostic can observe the same coordinator's browser
continuation while bypassing cached proof. It does not manually advance the job
and reports actual yields and advance timing under the unchanged full wall limit.

The Q100 authored pilot has separate, private owners. `Rb100Plan` declares exactly
100 packages, two structural realizations and family-scoped source/load/model
bounds. `Rb100ElectricalPilot` builds that inventory on one actual CircuitJS
graph through the existing assembly and low-level power-stage adapter, including
the E/F external RL harness endpoints. Model 4 supplies all contact/DC loads from
the bounded external LOAD12 bus with an explicit CTRL_RETURN common; converted
RAIL12 supplies the control rails and relay coils. Only the three named imported
load-return pads override the RB56 tail; its 20 power declarations remain exact.
External loads and converter internals do
not add physical packages. `Rb100PilotFaults` owns the complete electrical-reference
population; `Rb100PilotReference` runs the bounded six-context fault/repair/retest
sequence on that graph. `Q100ElectricalPilotDeveloperVerifier` borrows exclusive
solver authority through `PrivateSolverContext` and restores the exact predecessor.
`Rb100Placement` supplies private family physical intent from that same inventory:
the existing RB56 primary/secondary net classifier and drawing-space barrier,
family channel/purpose/interface region hints, unchanged margins and the existing
MEDIUM_BOARD@1 policy requiring bounded P07 routing with current density14.
The current private experiment selects the existing role-width interpretation;
this supplies physical widths and its existing P07 search choices together.
Physical intent declares primary
connectors LEFT and secondary connectors RIGHT before package variant selection;
nonconnectors retain NONE. The versioned private intent binds these inputs without
granting qualification. It selects the
bottom/connected-pocket demand before the board's immutable first attachment.
Its separate physical-intent version does not change numerical models or grant
P09 admission, a generated physical runtime or Player authority. Qualification
and private layout experiments remain scoped by the roadmap.
Reference v3 uses the existing owned temporal advance operation with fixed
100/50 us healthy and 50 us fault timesteps, exact accepted-step/time witnesses
and at most 64 steps per unit. Its operation deadline is 5 s; the executor's
500 ms inter-trial deadline remains separate. Independent report readers require
the mode, limits and complete context/count census. Historical reference reports
do not qualify the current protocol.
These owners grant no normal catalog, physical admission, production D01 proof,
session capacity or playable-family authority. The roadmap records their evidence.

Dependency interpretation v28 binds layout algorithm26, including shared
medium-placement corridor pruning and required-P07 grid admission before the
bounded route subset. Each medium plan
intersects the separating orientations supported by all selected mixed isolation
footprints before packing, including unplaced packages, then requires partial
domain aggregates to retain a compatible orientation. Empty intersections reject
explicitly. Pairwise clearance and full aggregate validation remain required.
Optional per-call diagnostics copy immutable failure bounds and distinguish an
unconstrained corridor failure from required-orientation pruning; they grant no
layout or electrical authority. Required P07 routing uses the backend's same
grid-admission arithmetic to filter prioritized placements before choosing at
most three actual requests. Original ranked scores remain intact; copied eligible
attempts and GRID_LIMIT skips have separate canonical receipts. Optional routing
keeps its existing selector. P07 snapshots the actual previously published PTH
tree endpoints for each branch and recognizes their permitted copper faces.
The router applies its complete existing endpoint/escape/collision predicates to
each actual target; unconnected same-net pads gain no endpoint authority. Final
strips identify the reached pad they actually contact. Restricted-policy face
limits remain separate from FULLER's two-face PTH capability. A nullable per-request
diagnostic copies terminal branch counters; sink failures retire that request
and rethrow on retry without publishing its private routing prefix.
The opt-in `TerminalOnlyDiagnostics` marker preserves those immutable scalar
snapshots and callback failure semantics without enabling the optional relaxed-
bound pristine copies when via capacity remains. Existing full diagnostics keep
their comparisons; zero-capacity comparisons remain mandatory in every mode.
Detached owners preserve terminal-only mode through a no-op sink that retains
no caller callback. The [focused prerequisite](task-evidence/Q100/terminal-only-diagnostics-r1/README.md)
qualifies this seam; the subsequent authored cohort telemetry needs its own
input, callback/copy ledger and NULL/OBSERVE comparison.
The existing width-independent turn lower bound also orders uniform FULLER
requests; uniform RESTRICTED keeps its original bound, and the role-width flag
still owns failed-net promotion. Difficult FULLER branches may construct a
directed fixed-obstacle distance bound once only one existing branch-work quantum
remains. Per-face Router query copies preserve the live layout, reservations and
prepared-net state. The field relaxes path history and ordinarily global via
restrictions; it supplies search guidance, not electrical behavior or a
completeness promise. Layout26 masks VIA edges when the fixed prefix has already
consumed the FULLER request's hole allowance, because production cannot take any
further transition. Only this zero-capacity case can discard states with a
completed negative distance. The existing clone/live-state/effect/layout
comparisons run for this case with or without a diagnostic listener; all four
completed stability flags are mandatory before pruning. Both start faces and
all represented goals remain in the field. Incomplete fields never prune, and
request/branch caps and observer checks retain precedence. Captured relaxed
fixed-prefix graphs keep their geometry-permissive VIA mask independently.
Staged comparison/field work and immutable pop-time priority refresh consume the
existing Session budget. Original late activation and ordering choices remain.

The Medium owner opts into a one-slot ordering stream. An unguided request keeps
its ordinary first success; once stronger guidance has intervened, the same
Session may consider its remaining existing orderings under one unchanged
expansion/via budget. Since 2026-11-13 the Medium generator also calls
`stopAtFirstSuccess()`, so its guided streams end at their first accepted route
(`FIRST_SUCCESS_GUIDED`): comparing the later orderings roughly doubled RB56
board construction work and exhausted the 640-unit generation budget. Direct
stream callers (contract fixtures, the parked Q100 pilot and the fixed-prefix
observation path) keep the comparison. Every yield passes routing guards before the generator
compacts, checks its envelope and applies the existing physical comparator.
P07 owns neither compaction nor scoring. Default first-success callers, including
the separate packing probe, retain their own API. One placement request still
produces one outcome/counter event; separate immutable ordering receipts record
actual work, request-local selections and comparison completeness. A valid
finalized candidate may survive a deterministic optional-comparison cap with
explicit incomplete status. Observer, cancellation and unexpected failures latch
and retire the stream; later calls cannot revive a pending route or complete a
failed job. Current replay/cache identities include the new interpretation.

An internal immutable branch-order strategy supports the private Q100 experiment.
Normal entry points select canonical nearest-to-reached. The explicit treatment
reuses P05's farthest chooser only for ROLE_WIDTHS internal pass1; pass0/pass2,
root/net order and the legacy-uniform pass2 lexical exception stay on their
existing paths. Detached Session copies retain the same strategy. This opt-in
seam changes no default policy, interpretation epoch, electrical model or Player
surface; its source/unit prerequisite and remaining authored experiment are
tracked in the [branch-order plan](task-evidence/Q100/branch-tree-order-r1/PLAN.md).

A separate immutable `NetOrderStrategy` carries the private minimum-pair
experiment through the generator request and detached routing continuation.
Only an ordering stream with ROLE_WIDTHS in internal pass1 can use it. Search
prepares each net's minimum Manhattan distance across all actual placed pad
pairs with long arithmetic, sorts paired nets by minimum then net ID, and puts
singleton nets last by ID. Pair preparation, insertion sorting and vector
materialization consume ordinary owner work. Search installs the complete
vector before applying existing failed-net promotion. Default callers retain
canonical ordering; branch choice, other passes, limits and epochs are unchanged.
An optional `NetOrderDiagnostics` callback fires after that installation and
promotion, before branch work. Callback failure uses the existing latched
diagnostic failure cleanup. Ordinary diagnostics receive no additional callback.

`SeededPcbLayoutGenerator` also owns an opt-in request-zero observation boundary
for two-layer Medium boards. It creates context from the actual pristine chosen
placement, forwards the request's diagnostics, records the ordinary typed receipt
and outcome, retires the route stream, then publishes an immutable event with no
live board/layout/session reference. The generator remains incomplete. A sealed
event prevents successor `advance()` before mutation; errors latch and retire
the stream without fabricating an event. The boundary neither substitutes for
normal finalization nor reports a rejected request as generator success.

The private qualification reader in `rb100-layout/branch-tree-study` consumes
source-pinned per-arm receipts and a separate process/index record. It reconstructs
branch-choice expectations from the pad census without replacing the solver or
live PCB graph. It separates search FOUND from proven publication,compares plain
receipt controls and observed branch controls,and requires matching prefixes for
first-choice attribution. Fixture acceptance is explicitly separate from native
process/context acceptance. The original [reader packet](task-evidence/Q100/branch-tree-study-r1/README.md)
is attached to its recorded v1 candidate. Current [v3 qualification](task-evidence/Q100/branch-tree-study-v3-r1/README.md)
preserves literal plus-sign pad identities and records live diagnostic pristine-
router clone transitions through the existing owner observer. The reader joins
each event pair to its later complete/stable branch snapshot. Raw owner work and
all resource caps remain authoritative; completed-request routing work excludes
only those verified diagnostic units. Zero-capacity common work stays included.
`ActualGeneratorBranchOrderStudy` drives the real generator,retains its actual
template/route through retirement,and reuses the existing native-context and
physical-oracle owners. Its separate PS5/JDK8 host closes source/tool/bridge
inputs before launch and requires independent reading plus root process review.
No production default,epoch or Player surface changes.

The preceding [v4 wire](task-evidence/Q100/net-priority-r1/WIRE.md) replaced the
farthest arm with minimum-pair net ordering and canonical nearest branches. Its
NET_ORDER record captures the actual installed Search vector and pristine
placement at the optional callback boundary. The independent reader reconstructs
the complete order from PAD coordinates and separately checks prior-pass yield
or failed-net promotion authority. A vector difference is attributed only under
matching census, context, counters, promotion and pristine prefix; it does not
establish the copper prefix of a later differing branch or a playable layout.
Raw preparation work remains charged. Current native source closure is1080 base
inputs plus writer, host, reader and wire, with the exact base pinned by the
reader. Historical v1/v3 packets retain their own source-bound acceptance;
current v6 headers reject versions1 through5.

The preceding [v5 diagnostic](task-evidence/Q100/outf-boundary-r1/README.md) adds a
matching fifth minimum-pair arm, recording the actual selected FOUND Node chain
and its actual Publisher through existing native reflection/observer boundaries.
No production hook is added. Native identity equality binds the generator Session,
route, Search, BranchSearch, Node and Publisher; temporary identity registries and
graph references are released before serialization. The recorder samples actual
pre/post fingerprint strings and raw geometry, Publisher stage/quality/handoff,
router READY/rejection and causal finalizer transition. Charged bounded CAPTURE
groups serialize canonical chunks; the strict reader recomputes path/guard,
geometry fingerprints/deltas, accounting and original request outcome. Only the
operation3/4 cross-arm comparison excludes transport operation/group IDs;
all semantic fields and individual group authority remain checked. A tiny actual
published path qualifies the observation path before the authored quality reject.
This private evidence closes no production routing or playable100 qualification.

The [v6 OUT_F graph diagnostic](task-evidence/Q100/outf-graph-r1/README.md) binds
the same retained rejected Publisher path to the actual Search face Routers and
BranchSearch goal/reached/start/root containers. The test-side
`P07ZeroViaGraphDiagnostics` owner explicitly distinguishes OUT_F's rejected-path
input from LOAD12's pre-result metadata. Its staged cursor preserves native
identity, geometry, prepared net/role width, effects and original path edges,
copies ordinary directed per-face masks and releases its sources on completion,
cancellation, cap or error. Read-only indexed ASCII body and copied phase-work
accessors support bounded transport without exposing mutable masks.

The recorder pauses the parent until cursor/source release and complete PUB then
GRAPH stream seals. Static payload adapters retain copied metadata rather than an
implicit enclosing recorder/parent reference; this closes the transitive retention
gap found in the earlier anonymous serializers. One reusable private line buffer
emits canonical ASCII/base64 rows and validates them during construction. The sink
accepts only its prepared row for the exact group. Preflight reserves remaining
units using actual chunk and JSONL lengths; copy, serialization, hash, constructor
and release work stay inside timed CAPTURE groups. Cursor work is charged once in
`graphCursorSteps`, separately from producer work. The original operation, group,
work, file and cleanup caps remain authoritative. Parent callbacks may resume only
after the required sealing GROUP; operation RESULT remains a strict closure.

The independent reader joins source tokens, Publisher/graph seals, path/goal hashes
and geometry, then compares queue BFS with heap Dijkstra for each eligible start
face. Each reachable goal uses its own positive Manhattan distance and three-times
length predicate. These are ordinary-edge length diagnostics: VIA/PTH transitions,
bends, path history, legal publication, whole-board routing and functional admission
remain separate. The tiny native canary has graph capture disabled and must still
actually publish/finalize. Qualification and actual authored budget fit are recorded
in the evidence packet; this ownership changes no production behavior or epoch.

Cap17 and cost240 qualifier v2 input specs require a relative
`frozenOracleDirectory` for the retained 1079-input graph oracle. These readers
bind current1080 native captures and current modules separately from the exact
older reader/exporter pair. Bounded no-reparse reads, full canonical graph
recomputation and post-read hash checks preserve the old oracle bytes; v1 or
omitted-directory specs reject. This is an explicit frozen test oracle, not a
cross-version production compatibility layer.

The graph exporter separately owns the fixed1079 source reference. Its current
API and CLI require an explicit spec-relative frozen-reader directory and the
exact d16 reader; source spec, pins, count and byte sum stay bound to that older
capture. Regenerated artifacts identify the current exporter hash. Cap17/cost240
do not load that current exporter: they use the exact retained4475 exporter/d16
pair to compare the original canonical bytes. Actual CLI checks separately prove
the regenerated artifact differs only in exporter provenance.

`VerifierIsolation` owns browser shutdown proof separately from generation. Its
bound-receipt wait retains a completed natural-exit proof only within that wait,
bound to the same record, retained attestation, process handle, PID and creation
ticks. First proof still requires two independent current absence observations;
reuse revalidates the retained capability. Live/transient results are retried.
Later descendant, kernel job, profile and listener proofs remain separate. This
host optimization does not change the15s shutdown or120s aggregate cleanup limits,
or any electrical/layout interpretation. Qualification stays in the task report.

Namespace validation proves RunRoot ownership and ancestors before its later
complete descendant reparse sweep. Nonmutable RunRoot no longer receives the
same recursive sweep twice in one census. Separate evidence/lease checks, both
censuses bracketing manifest writes, and final deletion checks remain required.
The mutable browser-profile path keeps its existing rules.

The existing browser-report runner owns optional `TraceRouteTiming` diagnostics.
It records monotonic route/phase/CDP request timing and read-only heap samples
inside the original route deadline. Per-route collections and the route list
are bounded at64 entries, with explicit totals, truncation and collection status.
Metadata excludes CDP parameters, expressions, URLs and response payloads. The
default path makes no extra diagnostic calls. Recorder failures preserve the
primary transport result/error; neither timings nor heap metrics establish a
generation phase, retained-memory cause or acceptance result by themselves.

After compacting a Medium route and positioning
its parts tray, the canvas owner completes board containment for every selected
Medium policy. It extends workbench dimensions without changing the board, tray
or conductive geometry. The roadmap records qualification of these changes.
The native `Rb100PhysicalDiagnostics` helper owns current policy/branch
observations, focused placement controls and the private paired actual-generator
capture runner. Its thin entrypoints do not grant
physical qualification. Obsolete single-face experiment entrypoints are retired;
`Rb100PhysicalReference` retains strict test-only physical oracles for future
explicit callers. Retaining those routines is not evidence that an authored100
layout passed them. A separate layered raster and finite-width P08 reference
check connectivity/geometry without replacing CircuitJS electrical behavior.
The test-only Python fixed-prefix graph codec/oracle accepts a separate generic
directed two-face bitmap protocol. It validates and freezes supplied arrays, then
uses independent Dijkstra with literal primary/secondary/via costs. It knows no
PCB predicates and cannot attest a capture or qualify a layout. A reachable result
stops at the first settled goal; counters explicitly describe work before that
termination, while its witness output has a64-state prefix and full-path digest.
Literal fixtures and independent tiny-graph Floyd-Warshall comparisons qualify
this test tool only.

The separate test-only witness metrics module consumes that oracle's complete
in-memory witness and validates its edges, cost and digest. It describes turns
with direction reset after a VIA, transition count, the all-hole budget and the
strict open-square via-spacing predicate. Spacing work is bounded and incomplete
checks stay explicit. Its strict CLI pins both helper sources and the complete
previously accepted B6 summary/receipt before graph interpretation, accepts only
the two recorded authored cases and emits bounded metrics without full paths.
These checks do not run another search or replay the production router. Every
result retains UNKNOWN production feasibility and false route/layout/electrical/
Q100 acceptance, including a result whose reported subset checks all conform.
The [diagnostic packet](task-evidence/Q100/fixed-prefix-route-diagnosis-r1/README.md)
records the two particular witnesses and does not exclude alternative paths.

A separate test-only minimum-via module uses layered0/1 reachability over the
same immutable codec value. Planar edges cost0 and face toggles1; starts all
begin at0. Each planar closure finishes before deferred VIA targets promote.
It retains bounded counters without predecessors or paths, and validates graph
content/digest through the existing codec before searching. Its CLI reuses the
pinned strict capture reader's provenance/path/graph checks and pins the new
helper before execution. Source-bound qualification separately compares the
count with the prefix-hole-plus-transition gate. A lower bound can exclude that
frozen branch under its budget; it cannot accept a route or establish that an
entire board is impossible. The [minimum-via packet](task-evidence/Q100/fixed-prefix-minimum-vias-r1/README.md)
records exact results and independent tiny-graph expectations.

The private `beginWithFixedPrefixObservation` generator entry point binds exact
layout/routing seeds, the complete priority-ordered eligible placement list,
actual selected attempt/request and raw placement fingerprint. Its P07 observer
selects a terminal failed branch before ordinary exhaustion. The router suspends
that transition while bounded copy, permission scan and comparison tasks run,
then publishes one immutable graph and resumes the same failure. Ordinary callers
retain the null observer. Isolated predicate copies and before/after comparisons
protect live fixed state, effects and layout; cancellation, stale ownership or
observer failure latches a fatal error. Full reached pads and additional reached
PTH endpoints are separate sets. Typed holes distinguish vias, plated holes and
nonplated holes.

Capture chunks return through the existing generator scheduler and consume its
unchanged case/unit budgets. Cheap copies/comparisons use the existing32768-entry
work quantum; permission scans use4096 probes, at most four internal chunks per
generator advance. Case units and internal observation chunks have distinct
counters. The strict capture reader binds graph bytes, lineage, a closed native
source inventory and process/cleanup receipts before invoking the independent
graph oracle. The relaxed history/global-via model grants diagnostic reachability,
with no route, layout, electrical or playable100 acceptance. The original B6 qualification records layout25/dependencyv27; newer captures
bind their enclosing current epochs explicitly.
The authored100 paired runner uses the bare generator with envelope=null on both
sides. Its lineage is not a ConstructionSession/Player supported-envelope proof;
THT_SINGLE_FACE@1 retains its existing16-part admission limit. No envelope or
public100 admission is expanded by this diagnostic.
The [current checkpoint](CODEX_TASK_REPORT.md) records its qualification status.

The native capture runner also has a private completed-NO_PATH selection mode
for current layout26/dependency28. It binds the selected request, placement and
net to the completed null-run policy receipt, then preserves the ordinary
null/capture canonical result and expansion parity. Its separate net-census event
uses the actual candidate board IDs and the same run, operation and graph digest;
it does not infer ownership from a boolean VIA mask. The current-prefix ledger
reader validates this census against every copied hole owner, joins VIA centers
to the immutable relaxed graph, and computes the unchanged independent minimum
VIA bound. Budget comparisons charge all prefix holes plus transitions and also
retain the four-transition branch bound. A permitted existing same-net VIA and a
blocked foreign-net VIA describe that fixed relaxed predicate only. Within-budget
bounds remain inconclusive, with UNKNOWN production feasibility and false
route/layout/electrical/Q100 acceptance. Default request0 capture and historical
v27 reader/oracle artifacts retain their separate contracts. This test-only mode
adds no Player capability, production policy, epoch or playable100 admission.

The native quality-path runner is also test-only. It follows the actual
generator-owned P07 Session/Search/Publisher through cached reflection, uses the
existing nonselecting observer only for request context, and single-steps the
existing work method inside the original native budgets. It reads complete
pre-guard metrics, confirms the next rejection on the same owner and resumes
ordinary parent accounting. Synthetic Publisher controls stop before geometry
publication. No reflected field write, graph callback or production seam is
added; unexpected retained yields fail before integration. NULL/PROBE logical
canonical, expansion, identity and no-layout parity are required. Manual cadence
and incomplete routeMillis are explicitly not default-performance evidence.
The separate strict Python reader binds the closed source census and native
outputs, recomputes scalar conservation/predicates and compares actual operation
statistics. Frozen helper modules are hash-checked, privately executed with
temporary module slots restored in finally, and get only explicit diagnostic
metadata overrides. Natural int/long counters and full placement
ranking remain distinct from routing budgets and P07 eligibility. The
[quality-scalar packet](task-evidence/Q100/quality-scalars-r1/README.md) records
the finite result and unqualified boundaries; this adds no Player capability.
At revision14, Rb100QualityPathContractTest replaced the scalar entry and retained
its scalar/parity/Publisher controls under diagnostic source revision14. At the
same quiescent pre-guard Publisher checkpoint it copies primitive start-to-end
Node states, checks predecessor object identity and immutable source state, and
emits the path only after confirmed same-owner rejection and terminal cleanup.
The independent path reader binds all ten records, the closed native census,
current authored identity and complete captured artifacts. It recomputes physical
grid coordinates, parent/state keys, headings, initial/step costs, metrics and
repeated cells/edges. Its pinned scalar validator runs privately with metadata
overrides and narrow error adapters; historical readers remain unchanged.
The [path packet](task-evidence/Q100/quality-path-r1/README.md) proves no legal
shortcut, alternate reachable route, layout or electrical qualification. No
Router query clone or new production seam is introduced.

At revision15, Rb100QualityShortcutContractTest replaced that Path entry/API under
diagnostic revision15. Its test-only adapter retains the actual BranchSearch
before Publisher handoff, verifies its endpoint/goal/face identities and holds
P07 quiescent while P07ShortcutQueryDiagnostics advances once per charged unit.
The helper copies actual Router predicate state, compares it before and after
queries, derives canonical single-splice Manhattan candidates, and memoizes
directed permitsLayerStep results with original start/root/reached authorities.
Anchors receive no endpoint authority. Every original found-path edge is also
required to pass. No route is installed. Exclusive synchronous caller ownership
from begin through completion is a precondition; incremental equality checks do
not certify arbitrary concurrent initial-copy mutation. Task allowances are
conservative budget debits; entry counters remain separate. The strict current
reader independently derives the family and candidate conjunctions from the
closed12-record source-bound wire. Historical readers remain byte-frozen.
The [checked shortcut packet](task-evidence/Q100/shortcut-query-r1/README.md)
records0 qualified candidates in that finite family and proves no all-path
infeasibility, route/finalizer/access/electrical/layout or playable qualification.

The current Rb100QualityZeroViaGraphContractTest and
Rb100Load12ZeroViaGraphContractTest share the typed diagnostic revision20 driver.
P07ZeroViaGraphDiagnostics owns test-only resumable
two-face Router observation, exact goal-union capture and compact directed mask
encoding. The actual BranchSearch binding includes policy, primary, eligible
initial faces, via cap and prefix holes; original endpoint authorities remain.
Every original found-path step must occur in the captured face mask. Native
capture installs no route and performs no shortest analysis. The new strict
read_quality_zero_via.py reader privately reuses byte-pinned pure validators,
checks the closed16-record v5 wire/1078-source census, and computes directed forward
BFS independently on each eligible face. It applies each goal's own positive
Manhattan3:1 length gate; it never applies the original630 limit to other goals.
Turn/bend/search/finalizer/access/electrical/layout proof remains separate.
The [zero-via packet](task-evidence/Q100/zero-via-graph-r1/README.md) records the
finite saturated-prefix diagnosis and independent Dijkstra agreement. Previous
shortcut helper/fixture and all28 previous Python files remain byte-frozen.
P07PrefixAllocationDiagnostics owns the test-only resumable creation inventory
on that same quiescent Publisher boundary. Rb100PhysicalDiagnostics binds the
actual source net-vector identity/order, next-fetch index, current net/global
branch ordinal, empty template and prefix hole objects/IDs/fingerprints. It
advances allocation before graph capture in a distinct charged value unit and
rechecks both source bindings through rejection/cleanup. Full known-net prefix
parsing supports slash-containing IDs; canonical Java UTF16 order and raw hole
fingerprints retain their existing meanings. Pairwise prior-creator/net-order
consistency and kind/net conservation establish creation ownership only, not
insertion chronology or all later uses of a reused hole. The current reader
migrates to v5/revision20, independently checks factory fields/fingerprints and
counts, and adds prefixAllocationObservation with false chronology/adoption/
qualification flags. The older28 Python files remain byte-frozen. Its measured
active time includes a complete placeholder JSON payload; only elapsed-digit
correction/final wrapper and later outer JSON are excluded, while case/unit
clocks include all work. The [allocation packet](task-evidence/Q100/prefix-allocation-r1/README.md)
records48 vias across32 prior branches/12 nets, without a production change.
P07AcceptedBranchCaptureDiagnostics owns test-only resumable observation before
and after a successful branch's normal Publisher. It retains actual initial
Node identities, validates the found chain and goal-face union, and binds each
post-publication transition to its VIA and each planar run to its trace. The
adapter pauses the same Search at both boundaries, checks original object/ID/
fingerprint retention, then releases the live capture before routing continues.
An internal inclusive creator-validation horizon permits the just-published
branch in the post inventory; source branch ownership remains unchanged.
The current reader independently checks the appended LOAD12 event and summary,
including exact native UTF16 body counts and global post-trace indices. Goal
cellCount means unique goal-bearing cells; work.goalCells counts every mask cell
scanned. Payload copies are debited; outer unit/case clocks include the final
self-referential time patch and immutable copy omitted from reported activeMillis.
The [LOAD12 packet](task-evidence/Q100/load12-branch-r1/README.md) separates normal
branch publication from route adoption, layout qualification and VIA avoidability.

The typed LOAD12 target captures its ordinary two-face graph after the immutable
PreResult and before normal Publisher work. Its GraphInput reads that same
captured Node chain, seed faces and goal bits; the later D_SENSE inventory supplies
no earlier geometry or goal authority. One target graph is captured per operation.
The LOAD12 operation still completes normal publication/post capture and later
D_SENSE rejection, and both targets retain NULL/PROBE accounting and cleanup.
P07ZeroViaGraphDiagnostics compares complete live geometry/effect streams by
SHA-256 and exact lengths plus container/key/object identity, with full fixed
Router comparisons before and after predicate queries. Prepared same-net/width
guards allow one fixed snapshot per face to serve as the query copy. Read-only
source fragments and incremental decimal/tuple encoding retain bounded work.
The r5 Result owns three private encoded mask arrays and a small immutable header;
it streams them through an exact base PrintStream without whole-body String
copies. The completed cursor clears all live/source references before returning,
and the adapter releases its jobs before successor work. Subclass sinks fail
before any prefix or array exposure. These are private native diagnostics; no
production routing or electrical behavior changes. The
[LOAD12 graph packet](task-evidence/Q100/load12-graph-r1/README.md) records current
validation and its limits; graph length relaxation supplies no legal-route,
VIA-avoidability, layout or playable100 proof.
The paired audit binds both operations' D_SENSE inventory rows and geometry to
the separate D graph. Standalone LOAD12 checks that later hash's format; its
earlier graph cannot independently supply the later D geometry authority.

PcbBoardLayout owns an opt-in CompactionCopyTask that copies and verifies pads,
components, labels, regions, holes, traces and provenance in charged steps.
PcbNetRouter.Router owns ChargedFixedGraphCopyTask, retaining the existing fixed
copy/comparison implementation while charging shell and row allocations and
rebinding to a detached layout and independent observer. Source and target
layout revisions, Router revisions, physical bindings and final comparisons
must remain stable before a result becomes available. The older synchronous
and observation APIs retain their existing callers and scheduling.

PcbLayerRoutingPrototype owns DetachedBranchCopyTask and DetachedBranchReplay.
The copy supports the actual pre-first-work FULLER frontier: two original seed
Nodes, consumed global budget, goals, distances, turn workspace, order, serial,
endpoints, prefix copper and fixed Router state. Large mutable arrays and
containers are allocated, copied and verified through bounded cursors; private
shell constructors do not recompute a branch or inject a found path. Immutable
physical values, initial Nodes and immutable PcbTwoLayerRules may be shared.
The rules contain no mutable layout reference. A distinct observer retains
cancellation/deadline semantics without sharing writable callback state.
Cancellation or stale-source failure discards partial results; a completed
copier releases source context while preserving its returned owner handle.
The replay runs the real Search and Publisher and stops after that branch's
publication, before another branch starts. Callers release the detached owner in a
finally path, including observer or routing failures.
Normal route overloads do not invoke these opt-in APIs.

The explicit-cap detached-copy overload bounds the requested VIA allowance by
the initial prefix-hole count and the source Session, Search and policy caps
before starting copy work. It installs that allowance on both copied owners;
the original owners and the two-argument API retain their source cap. It copies
the existing frontier and work state without rebuilding goals or injecting a
path. The reduced-cap literal runs a cap2 copy of a source48 owner through the
ordinary Search/Publisher to the prior VIA; its cap17 check covers entry scalars
only. The [reduced-cap packet](task-evidence/Q100/load12-cap17-r1/README.md)
records this prerequisite separately from actual LOAD12 cap17 routing.

The four-argument detached-copy overload also accepts an explicit effective VIA
cost for an initial FULLER frontier. Session and Search retain that immutable
value; Search transitions and both directions of the relaxed-distance field use
it. Ordinary constructors and the earlier copy overloads retain the source
policy cost. Before allocating a copy or calling its observer, the explicit
override must be at least the source cost and TURN_COST, and at most240. This
preserves the retained seed turn heuristic without rebuilding the frontier;
standalone relaxed-bound oracle cases may separately price edges at0 or1.
No enum, normal routing default, model epoch or admission rule changes.

P07DetachedBranchReplayContractTest uses the existing private seven-point
fixture and independent path, geometry, graph and creator-VIA expectations to
check the owner API. The original saturated cap2 is preserved, including the
nullable tree-goal terminal and TOP(310,320) landing on its prior VIA. Its old
synchronous adapter is retired. The accepted historical
[prerequisite packet](task-evidence/Q100/load12-replay-r1/README.md) and current
[charged-owner packet](task-evidence/Q100/load12-replay-actual-r1/README.md)
record separate validation boundaries. The small fixture does not qualify
actual LOAD12 routing, large-grid cost, a reduced-cap treatment or adoption.

Rb100PhysicalDiagnostics has a separate detached-baseline purpose, dispatched by
Rb100Load12DetachedBaselineContractTest, alongside its existing graph target.
It pauses the original LOAD12/73 initial frontier, drains the charged owner copy,
captures the copied seeds, and runs the real detached Search/Publisher. Single
steps are grouped within the existing32768 quantum and stop at stage1 with the
metric walk complete, immediately before the quality decision. Existing Pre/Post
cursors retain their strict quiescent/stage6 boundaries. Normal Publisher piece
publication can cycle stage5 to stage2; identity and terminal guards preserve
the same branch. Cleanup releases detached owners even on failure.
Fresh original captures then supply the comparison oracle while the original
operation continues to its unchanged later D_SENSE rejection. This purpose emits
one compact baseline event and honestly performs no full graph capture.

The native inventory/capture result owners expose their already computed immutable
geometry digests without extra scans, serialization or cursor work. Literal tests
compare these accessors against independent hashes of the live layouts.
read_load12_baseline owns its closed baseline spec, event and native-v5 wrapper;
private pinned scalar/ledger helpers retain their algorithms and independent
NULL/PROBE oracles. It compares source/clone values, lineage, hashes, publication
deltas and observed work, then rereads sources/helpers/artifacts. Current native
census is1079 inputs/223 contract Java files. The
[baseline packet](task-evidence/Q100/load12-baseline-r1/README.md) qualifies only
this actual same-cap48 branch replay within the original limits; it does not
qualify cap17, route adoption, an accepted layout or a playable100 board.

The same native entry has an explicit cap17 mode, admitted only by the maintained
single-suite dispatcher option. It copies the actual paused LOAD12/73 frontier
through the charged owner and uses normal Search/Publisher at detached cap17;
ordinary no-argument baseline behavior remains separate. Its r2 event retains
the existing cached clone and original Pre/Post bodies, plus a measured source
caps/frontier/counts/seeds sample after clone publication and before resumption.
No extra full graph walk is added to the charged operation. Full original
geometry identity is checked at its subsequent pre boundary, not claimed as part
of that immediate scalar sample. Failure progress preserves phase/exception and
does not translate arbitrary exceptions into NO_PATH or success.

The private export_load12_graphspec adapter retains full validated cap48 masks
and raw pre-state with source/artifact/helper pins. Its read-only builder lets
read_load12_cap17 recompute canonical graphspec bytes before independently
checking actual clone edges, goal-face membership, normal publication lineage,
source preservation/resumption and bounded work. The shared LOAD12 pre/source
validator accepts an explicit expected VIA allowance; omitted allowance remains
strict48 and cap17 is supplied only for the clone. Export output publication
fails on descriptor-close or temporary-unlink errors. These diagnostic owners
change no production routing policy, model epoch, Player surface or admission.
The [actual cap17 packet](task-evidence/Q100/load12-cap17-actual-r1/README.md)
records its finite qualification boundary.

The same single-suite entry has a separate cost240 mode. It keeps both VIA caps
at48, copies the actual initial LOAD12 frontier, and changes only the detached
effective cost from60 to240. Its event retains measured source-after state and
both original and copied Pre/Post bodies. Clone policy, primary layer and
effective cost are captured while live so later comparison never dereferences a
released clone owner. Failure progress retains a bounded Throwable stack;
exceptions still fail the operation. The private cost240 reader binds the actual
primary-face ordinal and independently recomputes seed, planar, secondary-face,
turn and VIA charges before checking masks, goal membership and publication.
Geometry/publication equality booleans whose clone digests are absent remain
explicitly unverified producer observations; they are not independent proof.
The [cost240 packet](task-evidence/Q100/load12-cost240-r1/README.md) records the
accepted finite experiment and its validation limits. It grants no routing
adoption or whole-board qualification.

DetachedBranchReplay transfers its completed Publisher through the single-use
takeOrderingContinuation seam. DetachedOrderingContinuation exclusively owns
the same copied Session, Search, layout, effective cost/cap and inherited request
budget. The sender loses access; the Session's ordinary advance/result APIs
cannot bypass the lease. The receiver advances only the retained ordering and
stops at ROUTE_READY or ORDERING_BOUNDARY before a template rebuild or another
pass. Consuming a ready result ends the lease; it does not certify completion
of the ordinary three-ordering comparison stream. Cancellation, stale identity
and observer failures close only the current lease. Actual owner work remains
separate from caller-charged handoff and finalization transitions. The
[ownership prerequisite plan](task-evidence/Q100/cost240-remainder-owner-r1/PLAN.md)
keeps source preparation, copy, branch, transfer, remainder and finalization in
one bounded operation. Small physical fixtures and the genuine saved7 owner
adapter are separate from the later actual LOAD12 remainder experiment.

The private --cost240-remainder mode uses that lease on the actual authored
LOAD12 prefix, source cost60/copy240 and cap48. Its test-only adapter retains the
real generator, outer Session and selected placement candidate. It preserves the
paused source without resumption and stops before a later ordering/template. A
ready result must belong to the copied layout; only that real result can enter
the existing production finalizer/comparator. Ordinary generator completion is
not inferred from this direct adapter. Typed route rejection stays distinct from
operation failure and absent finalizer/physical proof remains NOT_RUN.

The driver partitions one operation's charged controller calls, monotonic time
and actual owner work across preparation/copy/branch/handoff/remainder/reporting
and conditional physical checks. Search expansions are a separate counter.
The new strict read_load12_remainder.py consumer binds the exact native source
inventory/transport and copy lineage, recomputes phase/counter/budget relations,
and requires result identity to match the copied layout. Its synthetic success
controls do not attest an actual route. The [remainder packet](task-evidence/Q100/load12-remainder-r1/README.md)
records the observed boundary and unavailable independent two-layer access proof.

The private --cost240-guard mode observes the same copied current ordering.
Its test adapter retains the receiver's Search before sender cleanup, then
retains the actual BranchSearch across its transfer to Publisher. Cached scalar
reflection identifies a rejecting A_DRIVE stage1 checkpoint without traversing
paths or geometry on the microcall loop. Reflected primitive booleans use type
and value checks; their wrapper identities are not ownership identities.
Every attempted advance(1) contributes its actual lastWork in finally to the
existing controller group. API calls, owner steps and controller groups remain
separate counters under the same operation and unit limits.

The adapter copies at most4096 primitive path rows, derives metrics, serializes
UTF-8 and hashes the rows inside charged units. The final report streams those
retained immutable bytes beside bounded metadata and the exact base-payload
hash. Source snapshots and copied-prefix fingerprints are checked before and
after the unchanged guard call; retained live references are released during
cleanup. This diagnostic changes neither the production predicate nor routing.

read_load12_adrive_guard.py owns a separate strict three-record transport and
actual-command validator. It loads the unchanged base reader through a private,
hash-bound module, closes the source inventory, binds the selected checkout and
raw base payload, and independently recomputes grid cells, path keys, edges,
layer transitions, length, bends, direct distance and guard predicates. Prefix
digests are checked for lineage and equality; they provide no independent P08
or whole-layout qualification. The [guard plan](task-evidence/Q100/adrive-guard-r1/PLAN.md)
keeps route adoption, finalizer, physical oracles and playable100 acceptance
outside this finite diagnostic. No Player control or model epoch is added.

The private --cost240-guard-graph mode captures the actual same BranchSearch
with its existing FixedPrefixCaptureTask before that guard call. It copies the
complete directed two-face/history-relaxed edge, goal and static VIA masks,
binds root/reached/tree goal provenance and source conductor identities, and
checks source/effects/prefix parity throughout. R11 groups bounded observer calls
separately from actual continuation-owner steps and serializes, encodes and
hashes the same short-lived32KiB chunk; only encoded chunks are retained. One
charged report unit emits the immutable raw base/guard/graph records after
cleanup. The active graph and routing predicates remain the production owners.

read_load12_adrive_graph.py owns the separate four-record transport and strict
packed-mask decoding. Its private hash-bound pure guard validator remains
unchanged. The reader validates the closed source inventory, raw payload hashes,
all goal provenance, exact path/mask relations and observer/operation accounting.
Static VIA masks omit path-history spacing and remaining capacity; captured
connectivity therefore supplies neither path feasibility nor production route
acceptance. The [graph packet](task-evidence/Q100/adrive-graph-r1/README.md)
records hashes for exact controlled native artifacts retained in task-owned
scratch for a separately scoped later analysis. No alternative search or routing
treatment runs in this capture mode.

The separate offline analyze_load12_adrive_relaxed_bound.py adapter consumes this
exact retained capture through the unchanged hash-pinned reader at its original
source checkout. It rechecks bootstrap and selected-checkout helpers, source and
raw artifacts; it never resumes the owner or changes the graph. Its0-1 BFS state
is(face,cell,new-transitions), with planar pitch length/VIA zero length and the
necessary remaining-hole/transition cap. Per-goal Manhattan pruning uses each
goal's own3x-direct limit; the queue must drain before bounded exclusion. Omitted
bends/prior-via spacing make a superset, so exclusion is specific to the frozen
prefix and does not prove a board impossible. A non-excluded result grants no
feasibility. No witness, selected endpoint or geometry is emitted. Private test
observation of finalized distances is absent from normal API/CLI results.
One90s/640group/5s budget covers validation,32768-entry decoding/validation,
32768-token search groups, rechecks and one result preparation; opaque reader
work stays NOT_EXPORTED and actualP07steps0. Diagnostic1Mlabels/250Kqueue caps
are separate from production limits. See the [length-bound packet](task-evidence/Q100/adrive-relaxed-length-r1/README.md).

P07TwoLayerContractTest also owns the matched seven-point prior-via tree-join
contract. A fresh FULLER Session with explicit requestcap2 creates a via and
later reaches that exact existing barrel by a TOP planar branch. Read-only
source observation binds both face-goal bits, creator ID/object, endpoint and
unchanged hole count; production graph/P08/layered-raster and negative controls
check physical meaning. This adds no production seam or behavior. Default48
and all-face runtime remain separate from this [finite proof](task-evidence/Q100/via-tree-join-r1/README.md).
The current default-parity reader owns v27 metadata validation separately from
the frozen layout-transition reader. It verifies the historical helper's exact
source hash, extracts only its frame and case validators into isolated globals,
and AST-checks that only their dependency expressions change to an explicit
layout25/v27 guard. Original helper functions, catalog, geometry calculations and
retained numeric bounds remain unchanged. Raw native outputs stay byte-exact.
The capture reader independently closes its1066-file native inventory; the
selected regression additionally binds its consumed structural TSV fixture.
The published E06 candidate used v21 for its
accepted-memory boundary change. The published Q100-1 candidate used v20 for
the earlier E02/E04/E06 solver-policy corrections. The context binds declared
inputs rather than source bytes, so explicit epochs carry changed interpretation.
The declared model dump remains v7. Public saved sessions carry no proof grant
or solver memory; restore disables proof reuse and regenerates/reproves before
adopting current state. Private replay identities bind the dependency epoch.

Every generated board requires an operational-state owner before physical
materialization. Passive resistive compositions supply an empty owner; LED
bindings still observe their actual CircuitJS elements. The physical scene
adapter consumes that owner for every mounted part without a missing-state
fallback. A missing operational-state owner is rejected before physical materialization.

The existing Developer physical correspondence verifier snapshots raw route
source identities and layers for its single-face profiles. Its independent
centerline connectivity check joins captured geometry and pad coordinates,
then compares the resulting partition with logical nets. A padless tree-branch
endpoint requires actual same-net copper contact. Mixed-face/plated-hole layouts
are outside that verifier's scope and fail closed; two-layer conductor/routing
contracts retain their separate owners and gates.

The bounded assembly result retains its existing finished electrical
construction receipt for Developer inventory checks. A04 checks declarations
against the receipt, then compares the final graph by identity with that receipt
plus the elements owned by component bindings, connections, pad anchors and
scoped docking slots. Service completion expands the graph without changing
the pre-service declaration census or introducing another graph registry.

`TopologyPlacementGraph` owns canonical, immutable pad-link lists built before
placement. The planner reads those views directly. `PcbFootprint` snapshots its
fixed selection/courtyard/escape envelope with its immutable geometry and returns
defensive rectangles; the planner adds access and label margins. These derived
values preserve geometry and search order while avoiding repeated copies and
envelope calculations inside placement evaluation.

Each `PcbNetRouter.Router` owns a fixed, ordered column index over its courtyard
snapshot. Point and adjacent-step queries use that conservative subset before
the existing exact collision, escape and underpass predicates. Unsafe integer
projections and broader traversals retain full candidates. Copper occupancy,
reservations, search order and work accounting remain separate and unchanged.

Each layered routing search branch owns a primitive-key best-state index. Its
values are the same Node references consumed by offer and stale-pop checks;
replacements, serials, heap order and expansion accounting retain their owners.
It does not supply iteration order or retain state across branches.
The routing Session lazily owns six scratch arrays for FULLER turn bounds.
Each sequential branch fully refills them after the preceding search and path
publisher stop reading its bound; Manhattan distances remain branch-owned.
Sessions do not share this storage and release it on accepted/rejected completion.
Pad collision scans reject different immutable coordinates before comparing
endpoint IDs, preserving coincident-pad and value-equality decisions.

`SolverTimeObservationService` may retain each endpoint's last vector position
on its subscription. Every lookup checks that slot in the current live graph
for the current element; movement, removal or replacement falls back to the
existing membership search. These positions confer no graph authority. Clear
and unsubscribe retire them with the observation windows; owner, graph, epoch,
post, overlay and operation checks still govern every accepted sample.

Durable session reconstruction is a `PlayerSessionState` work cursor held by the
fresh installation. History units contain at most four ordered actions, each
with its original settlement and checkpoints; other phases remain separate.
The generation job reserves the PUBLISH budget before proof and charges each
unit during reconstruction. A private
single-use permit retains the pristine proof lineage and checks full current
dependencies, semantic state, temporal references, solver configuration and
continuity across yields. The final turn validates and attaches once. The
installation remains the sole candidate-abort and predecessor-restoration owner.
Normal generation still validates live pristine dependencies at publication.

Proof admission distinguishes mandatory work from optional first-ready service
waits. The provider's maximum, observations and complete hypothesis population
remain unchanged. The job admits the minimum plus the symptom/restore/publication
tail, then charges every actual proof unit against the hard cap and declared
maximum. Proof cannot consume the reserved tail; unfinished work fails and rolls
back without publication. Readiness still comes from the active solver graph.

The default `scripts/build.ps1 -Variant Player` binds `TroubleshootBuild` to a
constant player configuration. Developer menus, query flags and verifier dispatch
are reachable only in the explicit `-Variant Developer` target. GWT removes the
unreachable verifier code from player output. Both targets compile into a fresh
ignored module under the worktree's tool directory, on the installed output's
volume; promotion replaces the complete generated directory and rolls back if
installation fails. An exclusive per-worktree process guard serializes shared
compiler/cache work through receipt writing. Inputs are checked before and after
promotion. A receipt binds compiler inputs, variant and complete
deployed output. The launcher checks that receipt before adopting an existing
preview, so an old bootstrap file alone cannot establish freshness.
Pinned compiler-artifact checks use the shared direct-file SHA256 helper, which
does not depend on the launching shell's utility-module discovery.
`TroubleshootDeveloperVerification` owns the developer dispatch; `CirSim` keeps
only its guarded entry and failure adapter, with the existing live state owner.

`TemporaryMeasurementTransaction` owns source installation, acquisition, removal,
solver reconstruction and fail-closed power isolation. `CirSim` retains its narrow
simulation and power adapters. `TemporaryMeasurementSettlement` scans the installed
live graph, including the meter stimulus. A closed set of electrically memoryless
DC elements uses eight accepted solver steps; unknown, reactive or time-varying
elements use 10 ms of simulated time. DC source waveform and bias must also match
the static contract. Passive connection uses two accepted solver steps and
reconstruction uses one. Device-specific energy settlement remains
explicit. These are finite acquisition windows, not an assertion that every RC
network has reached DC. A wall deadline rejects incomplete work rather than
returning a partial reading. Solver exceptions stop the runtime and retain their
actual cause.

Completed resistance, continuity and diode samples may remain visible when their
own stimulus leaves residual charge. A new injection still requires READY; a held
continuity indicator does not keep its tone sounding during discharge. Mode,
target, graph and power invalidation clear stale results. Generated-board failure
messages stay generic on the player canvas, while the original exception remains
available to diagnostics and explicit developer views.

E02 rail contract v3 admits bounded reverse-input passive leakage. Its input
stamp uses the same non-regenerative delivered-current clamp as its current
accessor. Across adjacent solved points that cross a known output/dropout knee,
the regulator may use a bounded secant Jacobian; its physical current law stays
unchanged. Chord history is cleared on every timestep attempt, retry and reset.
Acceptance compares exact solved-node currents with the preceding stamped affine
model, including activation transitions, before CircuitJS may accept that matrix.
For a clipped evaluation strictly inside regulation, a chord may join that
current evaluation point to a raw point on a flat reverse/current-limit branch;
exact knee anchors retain their local derivative. `CirSim` validates converged
model domains before advancing time or invoking model callbacks. E06 likewise
checks its preceding input Norton stamp against the actual constitutive input
current; its clipping exception is restricted to the identical zero-drive branch.
These are solver convergence mechanics, not new physical laws or broader fidelity.
The E04 v2 decision output is a finite, current-limited branch from its supply to its output,
with declared headroom, leakage and sink behavior. Its delivered current loads the
real supply graph. Each solve/retry restores trial hysteresis from globally
accepted memory; Newton subiterations retain branch history within that attempt.
Finite subiteration-zero voltage guesses cannot trigger a new logic transition;
classification resumes on nodes solved by the current attempt.
The executor commits the final trial mode
through a pure element callback after boundary acceptance and before observations;
failed trials, retries and earlier model/event callbacks cannot commit it. Reset
requires the declared brownout recovery threshold before the first accepted HIGH.
E06 stages its solved receipt, next controller state and predictor in the same
element after checking the raw port envelope and finite derived power. Its pure
accepted callback commits that candidate only after executor event/boundary
acceptance. A new attempt and reset retire pending readiness. Semantic receipt
getters remain last accepted; CircuitJS physical current accessors can read the
validated provisional currents for pre-acceptance wire/scope sampling. Those raw
currents and scopes are provisional through a failed attempt until retry/reset;
time, scopes and earlier element callbacks are not rolled back here.

The model owns an immutable Developer observation snapshot of committed memory.
Stored predictor readiness is historical data, not a current reuse permit. The
numerical reuse guard still requires compatible controls and current executor
acceptance. Private solver restoration keeps boundary/observation invalidation.
Separate Developer canaries use a settled, exact RB56 QuickPlay predecessor and
an actual private E06 fixture to check callback/event rejection and predecessor
memory restoration. Their selection-only entry does not run the broad QuickPlay
mutation verifier or grant Player/catalog authority. Current qualification lives
in the roadmap/checkpoint; broad E06 nominal fidelity remains unqualified.
RB56 instrument admission v2 shares the same supported passive
differential path across resistance, continuity and diode modes. Power, reference,
isolation and residual-energy checks remain authoritative. Layout interpretation
20, public replay epoch `tsj-alpha/7` and dependency/model epochs v21/v7
invalidate earlier physical and electrical proof artifacts. Earlier public replay
epochs reject before session mutation rather than silently selecting new routes.

Generation stage elapsed time covers each contiguous stage visit for one
candidate, including gaps between yielded units. Initial, cross-stage and
cross-candidate gaps do not enter that stage span; the whole-job clock still
includes them. Rejection, stale ownership and terminal failures sample their
closing boundary. Per-unit deadlines remain separate, and an over-budget rejected
unit cannot retry. The issued receipt is a prepublication snapshot; the completed
job's PUBLISH elapsed value includes the final observed publication unit.

The dormant authored `ControlledIndicatorPcbLayoutFactory` and five unused
capability/catalog interfaces were removed after type-level caller, registration
and reflection checks. `E04DecisionControlPhysical` and `PcbPhysicalTransform`
remain live aggregate source files. `GeneratedBoardPhysicalTruthDeveloperVerifier`
names the retained generated-board correspondence oracle; historical evidence
continues to name its original candidate sources.

Preview identity protocol v2 publishes opaque path identities while retaining
source/output, PID, creation-time and port checks. The TCP fallback validates a
loopback Host authority on the selected port. Current status and the full planned
milestone catalog are linked from the compact roadmap/report into dated archives.

## Maintained Q30 qualification ownership and current gates

The Q30 workflow keeps three identities separate: the source snapshot for the
1,355 C621 application inputs, the `cold77-candidate-manifest.json` pins for
maintained helper and external matched-helper bytes, and the task-local phase
manifest's `workflowSources` map. `receipts.load_workflow_manifest` validates
the cold manifest. `qualify.py` validates the phase manifest, checks the selected
phase's required source owners before and after execution, and accepts only a
worker result bound to that phase, manifest and source binding. Helper hashes
are captured from their actual frozen bytes rather than duplicated as constants
inside each helper. The accepted qualification source identity is
`87bb04f707ccaf57f92c5d38fdbf4db199d63359c573725fd34bac61484226d7`. Parent accepted
Q30 at09b79b31 within its documented host/corpus scope. The local enablement
changes the catalog flag and developer verifier census, followed by four native
contracts, an actual production build and one headed normal QuickPlay launch.
Normal Q30 registration is now true. [Local enablement evidence](task-evidence/Q30/qualification-workflow/local-enablement-20261005/README.md).

`serial_runner.run_command` owns Windows host phases in native process jobs;
`serial_runner.run_serial` owns the ordered cold77 cohort. The shared
`windows_process_identity.py` owns native process birth identity and handle-based
cleanup. `cold77_batch.py` validates the cold manifest and the exact grant before
launch; `cold77_case_worker.py` owns one guarded cohort member. The existing
application auditors remain the electrical and scale oracles. Per-case receipt
schema 1, electrical reader, seed order, and 90,000 ms / 640 / 5,000 ms limits
remain unchanged.

`private_qualification.py` prepares and builds only a private OS-temp copy and
owns the private menu/archive phases. `audit_release.py` owns release checks;
`visible_repair.py` owns headed repair evidence. The actual JDK 8/GWT 5 private
build and source-only archive passed. Headed production preview20/30/40
repair/retest passed through ordinary input with served-input/CLI/cleanup proof.
The later private menu gate passed33/33 launches, all three replays, stale-v3
rejection, privacy and owned cleanup; parent independent review accepted those
receipts at2a482. The original91.616s failure remains preserved with unknown
failed seed/cause. The original release remains BLOCKED because its audit finished
after the approved window; parent directs disclosure, with later absence proving
present cleanup only. Each C621 phase retains its actual manifest epoch. All1,355
compiler inputs, nine jars and357+6 compiled/deployment outputs were audited before reuse.

The existing `private_menu.py` now owns an opt-in bounded normal warm path using
ordinary exact-seed UI input. Its forwarding-only observer binds browser monotonic
action-to-terminal-view timing to the exact seed and generation token. Each frozen
accepted candidate is constructed then immediately repeated in the same document;
the existing native job owner bounds each serial slice. Product failures and failed
priming remain distinct from a completed measurement; ERROR replay metadata never
certifies a rebuilt identity. Public stage samples do not supply exact internal
cache/work/rejection counters. This qualification observer does not change normal
admission, product timing limits, public behavior or save/replay formats.
The observer follows PlayerSession's separate begin/completion token increments
and saves observations before browser close even on failure. Four focused contracts
and the actual frozen 77 normal priming/repeat pairs pass; warm p50/p95/worst are
12.552/18.313/20.066s with no failures.
The first incorrect-token observer attempt remains separately preserved.
See [normal warm evidence](task-evidence/Q30/qualification-workflow/normal-warm-20261005/README.md). No phase
result alone enabled Q30; parent independent acceptance has now been recorded. See [current warm preparation](task-evidence/Q30/qualification-workflow/warm-preparation-20261005/README.md)
and [accepted menu evidence](task-evidence/Q30/qualification-workflow/menu-diagnosis-20261005/README.md).

## Windows Quick Play preview lifecycle

`Start TroubleshootJS.cmd` calls `start-preview.ps1` for the production Quick
Play page. The launcher checks for an existing owned preview, archives only
provably stale local state, and starts `preview.ps1` with a 60-second readiness
allowance. The child computes execution-tree provenance before binding its
loopback listener; this work can exceed the former 15-second allowance. Empty
stderr after a readiness timeout yields an explicit timeout message and proven
process/listener cleanup, rather than a null-method error. The CLI suppresses
PowerShell's unapproved-verb import warning for this internal module.

`stop-preview.ps1` first uses the full recorded PID, start, parent and command
identity. When the short-lived launcher parent has exited, it also accepts a
detached preview only after the recorded parent is positively absent, the
current process matches its PID/start/command/script/port, the live loopback
identity route independently confirms the same worktree/script/PID/start/port,
and a final process query still matches. Exact stop and listener-absence proof
precede state deletion. Ambiguous identity retains state and the process.

## Packaged download (X09)

`scripts/package.ps1` owns the distribution. From a clean commit it builds the
Player variant and writes `dist/TroubleshootJS-<date>-<commit>.zip` with fixed
entry order and timestamps. The zip holds the compiled app (no developer pages,
symbol files or icon fonts, which the player screens do not use), the loopback
server and player notes from `packaging/`, the licences, and a `git archive` of
the matching source. `packaging/serve.ps1` listens on 127.0.0.1 only, answers
GET and HEAD for files under `app/`, and refuses other Host names. It is separate
from the verifier preview, which carries provenance and ownership checks that a
player download does not need. Support scope is in [SUPPORT.md](../SUPPORT.md).

Keyboard: holding Tab shows the copper side only while the pointer is over the
board. Elsewhere Tab moves focus, including onwards from the board canvas.

## Procedural Quick Play admission and exact replay

QuickPlayAdmission version4 supports normal-player-enabled family/profile request
identities. Registration alone remains available for developer qualification.
`PlayerLaunchRequest` checks the same normal-family gate before a public request
can reach session mutation, so held families reject in launch, replay and public
save parsing even with an available profile. Broad support also checks the flag;
the coordinator retains its pre-cancel and publication guards. Private session
identities keep their separate qualification path. Enabled exact requests retain
their existing profile assessment rather than adopting broad-seed declarations.
The normal menu exposes eleven enabled pairs: nine EASY synchronous
leaf families (including SENSOR_CONTROL), the composed MEDIUM family and the
accepted Q30 multi-rail MEDIUM provider. Other available difficulty labels do
not advertise electrical content that has not passed that profile. Fresh signed-long
entropy is never reduced to reference seed lists. A bounded page-session root
history prevents recent New Board launches from reusing an identity even if the
entropy source repeats. Normal
leaf/composed/multi-rail geometry reaches seeded placement and routing; authored
full-board fixtures remain developer-only. Named streams vary actual positions and
copper while preserving declared nets, packages, regions and connector roles.
Small and composed boards use bottom-face copper with real through-hole packages
and unchanged P09 access/physical limits. Q30 uses its separately versioned
medium-board admission token and qualified MEDIUM_BOARD@1 routing policy; it does
not enlarge P09.

Assessment3 extends the admitted size guard only for the exact RB56 normal
physical identity to40–60 packages; other normal owners retain40 and synthetic
classification retains20. Package count adds no score. The staged RB56 provider
declares MEDIUM, but its normal catalog flag remains held during qualification.
Its normal `advanced-control@2` request resolves current placement15; explicit
private saved placement versions remain separate. The opt-in private verifier
can validate `assess(...).require(MEDIUM)` on complete cold solver proofs without
granting normal publication. [Profile checkpoint and remaining normal gates](task-evidence/REL-B/rb56-medium-qualification-r1/README.md).

Every normal launch has at most four deterministic candidates sharing the
existing 90-second, 640-unit and five-second bounds. The staged normal-medium
policy is `NORMAL_MEDIUM_EXECUTION@2`, with the same 90,000 ms cumulative limit.
The earlier 300-second production policy was not authorized and is retired.
Q30 remains available for private qualification and is now enabled for normal
local play after parent acceptance of the documented scale/performance evidence.
`PhysicalBoardFingerprint` records exact full geometry for evidence and a stricter
novelty identity that ignores the seed, fault, values,
board translation, outline-only differences and route-tree segmentation while
comparing the merged drawn copper. The generation coordinator rejects
a repeated physical realization before electrical proof and checks novelty again
after complete validation, immediately before publication.
Its page-session history retains sixteen successful New Board signatures. Exact
replay bypasses this novelty gate and remains a single exact candidate. Only typed
expected rejection followed by successful
owner restoration permits retry. Timeout, exhaustion, cancellation, stale ownership,
programming error and cleanup failure never publish. Difficulty is computed from
complete current diagnostic/repair evidence. Qualified EASY and composed-MEDIUM
content is enabled; HARD/PSYCHOTIC and unimplemented family/profile content are
not made playable by layout policy. Q30's catalog registration and plan-4
20-40-part variation are accepted within the documented host/corpus scope.
Historical passes under the rejected 300-second policy do not qualify the
authorized 90-second production limit.

Controlled composition stages routing before electrical allocation. Its sealed
coordinate result belongs to the exact immutable request. Hypotheses may copy that
geometry, but create fresh electrical/runtime and proof owners. Geometry is revalidated;
foreign-request reuse fails before allocation. This geometry cache contains no
electrical readings or repair proof; D01 proof-value reuse has its own identity
and fresh-owner validation. Exact replay is tsj-alpha/4; old epochs reject. Dependency interpretation
v16 captures admission4/layout15 and the current dump-model v6. Eight entropy
bytes travel as canonical signed decimal text,
never through a lossy JavaScript Number.

The removed `ControlledIndicatorPcbLayoutFactory` contained an unused authored
fixed reference layout. The composed player path uses
`BoundedGeneratedBoardAssembler` and the common seeded placement/routing session;
the authored factory is retired. Three stale leaf generator
fields that constructed unused layout generators were removed.

New loose catalog axial resistors may be unformed. Compatibility queries are pure;
owned installation forms target geometry, validates mounted commit and compensates
that formation on abort. Direct catalog installs bind before acquisition validation.
Originals, other packages and formed parts retain strict compatibility. Compaction
retains a legal routed input when contraction would violate existing detour limits.

The 19-suite/144-case evidence below belongs to the historical post-P09 source
candidate. The rebuilt procedural browser matrix covers the ten families that
preceded Q30 registration and passes three launches per pair, exact replay,
privacy, power isolation and owned-process cleanup. The current source catalog
has eleven registered entries, including the implemented Q30 candidate,
and eleven enabled normal-player entries after Q30 acceptance. See the
[historical evidence](task-evidence/ProceduralFamilies/README.md)
and the [historical ten-family matrix](task-evidence/D01/quickplay-procedural-matrix.json).
The [historical eleven-family matrix](task-evidence/Q30/normal-admission/browser-modern-22-root-result.json)
records historical launches and replays under the rejected Q30 deadline.

## Production physical qualification (P09)

`SupportedEnvelope` is the versioned normal physical-policy registry. The current
`THT_TWO_FACE@1` admits bounded top-mounted, unrotated catalog through-hole
packages with copper on either or both faces, up to the router's via bound.
Every hole must be a via joining its net's copper on both faces. Board dimensions/aspect, catalog multiplicities,
terminal/net counts and degree, placement domains, route cost, probe/land/trace
floors and deterministic work limits are explicit. Factory links, extra
drills, covered traces, isolated domains, SMD and new pose mixes are not qualified
for normal production. Existing P06/P07 developer prototypes remain separate.

The immutable generation request declares this envelope (request canonical v2).
Dependency epoch v9 includes the complete policy/resource fingerprint; a profile
cannot weaken it or reuse a receipt across a changed interpretation. The staged
installer checks before detaching the live graph, at physical admission and again
at publication. Legacy normal live admission and normal composition installation
also require the policy. These are necessary bounds, not cached physical PASS:
full geometry, actual copper/solver correspondence and real diagnostic proof
remain authoritative. A disconnected board can pass counts and still must fail.

Initial temporal admission does not infer healthy output from a paint slice.
Graph correspondence remains immediate, while the independent family health
predicate runs after the full owned startup profile and before recording healthy
success or applying the fault. Settlement still uses the separate healthy-phase
state; UI acceleration cannot shorten a proof recipe.

Solver snapshots own an immutable scheduler checkpoint as well as the original
queue/event handle identities. Pending order, cancellation flags, accepted time
and queue terminal state are restored only to the same graph/owner. Private
proof events cannot leak into the restored public timeline. Ordinary backwards
time, foreign checkpoints and reentrant dispatch still fail closed. This restores
scheduler state, not arbitrary external side effects of callback actions.
The RC verifier now waits for the existing bounded owned settlement between
dependent public actions. Its empty-slot render proof requires absent installed
body/leads and retained board pads; it cannot excuse a missing installed provider.

The frozen structural corpus records every rejection and separates routing/access
results from compiled electrical/gameplay proofs. Limited two-layer production
adoption is rejected for this epoch. Neither P08 scaling nor a sixteen-part label
qualifies arbitrary circuits or Q30/Q60/Q100. The post-P09 arbitrary-seed Quick
Play population gate remains separate. See [P09 evidence](task-evidence/P09/README.md).

## Scalable physical validation and copper projections (P08)

`PcbSpatialIndex` is a linear-storage, deterministic interval broad phase. It
selects an axis from actual geometry, retains closed-boundary contacts and layer
masks, and returns candidates in canonical source order. The conductor builder
and clearance validator still execute their exact physical predicates. Swept
copper bounds and decoded trace coordinates are captured once per validation.
Dense overlap still requires quadratic candidate-pair work; sorting and graph
construction add overhead, and no universal speed-up is promised.

`PcbConductorGraph` indexes immutable surfaces and memoizes its pristine partition.
Every cut snapshot rebuilds full global connectivity and the canonical actual-pad
lookup for each physical island. Solver correspondence remains freshly observed;
a two-way island/root bijection replaces pairwise equivalence comparisons without
turning component conduction or logical net labels into permanent copper.

`PcbCopperViewCache` retains only one current immutable surface projection. Its
key is exact copper-snapshot identity, every camera-transform scalar, face and
explicit projection policy version. A new geometry/package owner never aliases an
old entry merely because a hash or canonical copper string matches. Arrays and
returned geometry remain defensive. Physical part occlusion and actual instrument
readings are not cached; rendering and hit testing use the same projected surface.

No incremental-validation shortcut was introduced. Edits still run full relevant
layout/contact/clearance and global connectivity checks. A local change cannot
reuse a prior PASS or hide a remote short, a missing via or a topology split.
The current brute-force conductor oracle is test-only and deliberately independent
of the interval candidate implementation. It is not shipped in the GWT runtime.

The P08 scale corpus includes frozen mixed-package RB15/RB30/RB56/RB100 inventories
on deliberately roomy validation-only trees, plus point fixtures and dense shared
copper. These measure validation, not production routing or playable large boards.
Thread allocations and explicit index payload are distinguished from retained
heap; JVM timings are not browser FPS. See [P08 evidence](task-evidence/P08/README.md).
P09 separately qualifies the restricted normal envelope; P08 itself makes no adoption claim.

## Two-layer routing and interaction comparison (P07)

`PcbLayerRoutingPrototype` is an explicit developer-only, plated-through-hole
comparison. Four policies share frozen netlists, packages and placements;
normal generation still uses P05. Surface-only pads fail closed rather than
acquiring an imaginary second land. This does not retire P01/P02 SMD geometry.
The prototype reuses the router's exact per-face obstacle/escape/clearance
predicates. Bounded A* carries face, direction and transition count, orders ties
and nets deterministically, charges vias and secondary-face travel, and publishes
only fully validated private candidates.
Each branch snapshots the ID-ordered holes and immutable hole bounds after the
preceding path publisher finishes. The private layout owns the hole map; a branch
cannot publish holes while it searches, and the next branch reads a fresh census.
This removes repeated collection walks and bounds allocation from via-fit checks
without retaining a second geometry owner. Closed copper-overlap checks promote
each coordinate to double before adding its integer width: these two-int sums
are exact throughout the full int range, including sums beyond that range, and
retain the same inclusive edge comparisons as the widened-long oracle.

Limits: two faces, three orders, 250,000 grid cells, 100,000 expansions per branch
and one million total. Restricted routing allows two transitions per branch and
eight board vias; fuller allows four/48. Via costs are 160/60; secondary-face step
surcharges are 8/2. P06 count/density limits still govern declared fixed links.
No automatic link insertion is claimed.

`PcbTwoLayerRules` independently checks whole swept strokes, plated lands and
clearances. Primary/secondary corridors constrain both faces and vias. The P02
conductor builder owns physical islands and explicit plating; projected crossings
do not join. Vias have typed exposed top/bottom lands and a plated barrel, not
logical-net shortcuts. Their 2-unit drill and 6-unit land radii are drawing units,
not manufacturing or mains safety ratings.

`BoardCopperProbeTarget` captures the current copper snapshot and resolves an
actual bound pad on that physical island. Floating copper cannot borrow an
endpoint because a net label matches. Renderers report stable surface identity
through `CopperProbeProjection`; the host requires current face, exposure,
geometry and a rendered marker. Hidden, cut and stale surfaces reject. The
instrument owner clears invalid contacts on physical projection changes. A flip
changes the view, never terminal identity or electrical connectivity.

The debug-gated P07 bench proves separate 5 V and 7 V loops in real CircuitJS,
actual via/underside mouse measurements, face isolation and owner restoration.
Cuts remain immutable comparison snapshots; disagreement with the actual solver
graph rejects. That bench has no live repair; player cuts and jumpers on the
cracked-trace indicator family are owned by the E08 live adapter instead.
Two-face layouts were developer-only at that stage; the shared layout section
above records their normal adoption.

The frozen RB30/56/100 comparisons are structural, not playable customer boards.
A second layer helps some RB30 requests but does not rescue the tested 56/100
requests within the bounds. Same-inventory area is unchanged; pixel target
estimates are not human usability measurements. See [P07 evidence](task-evidence/P07/README.md).

## Raised factory-crossover prototype (P06)

`PhysicalPackageGeometry` optionally owns an immutable `RaisedCrossoverGeometry`:
local insulated passage, elevated conductor-bottom height, insulation thickness
and supported copper-height envelope. These are drawing units, not millimetres
or a manufacturer clearance/rating claim. The declaration must span the courtyard,
intersect its body, and exclude exposed pads, both lead states and probe surfaces.
Package pose, mirror, equality, copying and sealed geometry fingerprints retain it.
The full courtyard still governs component placement.

`PcbComponentPlacement` projects that declaration. `PcbNetRouter` and the independent
layout validator permit only the complete swept copper/courtyard intersection
inside the declared same-face passage. Existing foreign-pad, trace-clearance,
endpoint-escape, connectivity, route-quality and bounded-search rules remain.
A flat axial body has no exception. Other-face copper follows the existing layer
rules, not the underpass permission. No public copper junction is created at the
visual crossing.

`PhysicalPackages.RAISED_FACTORY_LINK` has two exposed terminals, an insulated
body and no package-internal copper union. `FactoryLinkSpecification.STANDARD`
requires a real finite 50-milliohm `ResistorElm`; that value is the fixed low-voltage
prototype model, not an ideal wire or a thermal/current rating. Construction and
service inventory reject mismatched package/specification/backing declarations.
`ServiceableBoardConstruction` adopts the existing `PhysicalServicePart`,
`ServiceComponentSlot` and scoped service controller. Removal, lead lift, catalog
replacement and reinstallation retain the existing live mutation, power, probe,
provenance and rollback owners. Component conduction is deliberately excluded
from permanent-copper projection. Removal disconnects the actual link's solder
attachments, not the copper underneath it.

`PcbFactoryLinkPolicy` enforces the prototype's count/density envelope: at most two
links, one plus one per twelve non-link parts, and at least 60,000 board-area units
per link. It declares a 32-candidate ceiling and proposes a 400-route-unit link
penalty for later strategy comparisons. P06 does not install an automatic link
insertion search, relax normal diagnostics, or change the Quick Play seed set.
Any raised package in `GeneratedBoardInstance` requires a fresh, explicitly
**developer-only** construction and the exact finite backing. Normal admission
remains rejected until P09 qualifies the changed topology with its affected proofs.

`P06FactoryLinkFixtures` freezes matched linked and all-copper controls;
`P06FactoryLinkPrototype` builds independent 5 V link/load and 7 V underpass loops.
The debug-gated `P06FactoryLinkDeveloperVerifier` exercises the real solver,
production service/probe paths and exact prior-owner restoration. Its optional
bench is not a normal customer challenge or a substitute for diagnostic proof.
See [P06 evidence](task-evidence/P06/README.md) for measured tradeoffs and limits.

## Physical service and the post-REL-A workbench

`ServiceableBoardConstruction` completes every currently playable physical
position before `GeneratedBoardInstance` captures its construction oracle or
publishes geometry. It receives component specifications, packages, electrical
bindings and the physical runtime, without a selected fault or diagnostic
hypothesis. Existing typed resistor, diode, LED, capacitor, transistor and relay
providers own their healthy and faulty instances alike. Supporting ceramic
capacitors use the same capacitor owner with their nonpolarized package and
compatible catalog. Arbitrary developer-only packages retain their declared
behavior; the current-family coverage gate requires a real service owner for
every playable position.

Directly wired supporting parts receive separable, owned CircuitJS attachments.
Construction preserves the original board copper endpoints while relocating the
part's electrical posts. `PhysicalServicePart` and `ServiceComponentSlot` provide
real fuse and connector service. Each connector has two independent metal pins;
explicit generator-owned harness declarations identify its external cable ends.
The connector does not short those pins together. A removed connector loses its
solder attachments and cable contacts. An output header without a cable has no
invented external connection. `PhysicalMutationSlot.Docking` declares these
contacts to the existing mutation scope, active-graph rollback and runtime
invariant. Graph verification permits their absence only for an empty declared
position, and copper projection excludes them from permanent PCB copper.

Action discovery reads registered physical capabilities, exact part identity,
mount state, package compatibility, accessibility and the existing owner, power,
meter and transaction guards. Private fault metadata is absent from menu
construction and capability discovery. Execution retains existing fault-effect
ownership where needed to keep the real removed or installed part's electrical
model coherent. Originals retain their source-slot installation rule; purchased
parts can move to other eligible positions while keeping their original inventory
and provenance. Compatible wrong values remain installed and are evaluated by
CircuitJS and customer behavior. Parallel Dual Indicator admits resistor faults
at either R1 or R2; both positions always have their physical service providers.
Live LED observations follow the current installed electrical element.
The normal READY state does not reassert the original fault symptom after player
edits. Initial healthy/faulted validation remains at admission; runtime graph and
ownership checks remain active, and customer retest judges current behavior.

Stored-energy readiness enumerates the current runtime's physical capacitors,
including supporting-capacitor replacements and loose charged parts. Installed
storage guards its board nets; loose storage guards its own probe terminals.
The existing owner, isolation and accepted-solver-observation checks still apply.

The larger serviceable graphs keep CircuitJS's wire-current calculation and its
original dependency order. Analysis now resolves neighbor post indices once;
each scheduled current refresh still sums actual element currents. Every graph
analysis rebuilds this adjacency. The compiled service/alpha checks compare it
exactly with the original coordinate-lookup algorithm from identical inputs,
restore the previous wire samples, and reject a deliberately stale post index.
Solver equations, stepping and generation budgets are unchanged.
Analysis also freezes each node's voltage recipients in their original order.
Exact ideal `WireElm` instances bypass only inherited empty iteration/current
callbacks; other models and wire subclasses keep their callbacks. Constant
matrices are checked after reduction and linear factorization. Dynamic matrix
stamps check both their input and accumulated value, including constant-row RHS
contributions, instead of rescanning unchanged cells after every trial. Real
nonfinite-stamp and overflow canaries accompany the existing solver/model,
ownership, callback and cleanup gates.

Crout factorization accumulates each column in the original ascending order of
terms. Each CirSim owns reusable scratch lists of numeric rows with nonzero
finalized lower-column entries. Pivoting exchanges unique row references, so
these lists follow the values without index repair; all matrix references and
counts are cleared in `finally` after every factorization exit. Standalone calls
use their own scratch. Full finite-input scanning, arithmetic guards, pivot
selection, tiny-pivot handling and substitution remain unchanged. Zero factors,
coefficients and finite zero scaling products need no numeric update. This
reduces work between disconnected tray islands without removing their models.
Pivot scanning also skips exact zero entries while retaining the later-row tie
when the entire candidate column is zero, including signed zero.
An empty lower or upper list performs no trailing update. Nonlinear trial restore
copies only the reduced prefix of each independently owned original matrix row;
the pinned GWT array-slice helper retains primitive-array metadata. The original
matrix remains at its full analysis size and never aliases a mutable trial row.
`LuFactorizationChecks` retains the original algorithm as an independent JVM/GWT
oracle for numerically exact factors, pivots and solutions, including late
pivots, underflow, inversion and failure recovery. Signed-zero bit identity is
not promised. Scratch capacity survives reuse; mutable matrix state does not.

The production workbench uses a shared camera for the PCB and its adjacent metal
Parts Tray. The PCB flips inside its outline while the tray remains on the bench.
Pan limits retain half the PCB area at overview. At high zoom the limit is
half the maximum PCB area that can fit in the viewport, including diagonal
drags; the tray never counts toward the required visible PCB area. Camera paints coalesce through animation
frames without advancing the solver. Wood grain is deterministic, subtle,
world-anchored canvas geometry with bounded visible detail. Component bodies,
metal terminals, mask and copper retain their canonical physical geometry.
Lifted leads use one appearance/probe projection, including their actual bent
tip in selection and drag bounds. Body selection remains available in meter
modes; conductive targets retain red/black probe priority. Context actions and
board/tray dragging invoke the existing guarded physical operations.

`WorkbenchRenderHost` attaches a backend to immutable `WorkbenchPhysicalScene`
snapshots and resolves its stable hits through the current physical owner.
`CanvasWorkbenchBackend` adapts the production painter.
`SvgWorkbenchCanaryBackend` is the small developer RENDER-0 proof: it consumes
the same board, component, terminal, pad and copper identities and can detach
without rebuilding the challenge or solver. It is not another electrical model
or a completed alternate product renderer. Attachment tokens reject stale and
foreign hits; marker/hit queries refresh current mount state. The compiled proof
checks solver identity, real meter results, actual repair, immutable scene
collections and cleanup. Layout and interpretation epochs are now 8.

## Workbench progress, compact placement and instrument presentation

`GenerationProgress` reports six completed stages and actual proof-work units,
not a time estimate. A narrow public snapshot excludes catalog construction
outside Shop. The adapter refreshes preparation/retest status without advancing
simulation. Player preparation pauses while its tab is hidden and resumes the
same job: `ForegroundGenerationClock` excludes only hidden idle time, retaining
all accumulated active time within the request's 90-second execution policy.
Developer verification keeps wall-time budgets. Only the isolated private
diagnostic measurement path may request an extended allowance. The continuation/watchdog is revoked at
terminal completion, and completion is delivered even if UI restoration throws.

Job and solver deadlines read `MonotonicClock` (`performance.now()` in the
browser), never the wall clock. The wall clock can step backwards, which the
deadline owners treat as expiry.

`PcbPlacementCompactor` removes empty routing-courtyard bands and, for explicit
normal packing4, runs one bounded connected-vacancy pass. A separate paired pass
runs only after the generator selects its routed incumbent. Each pair must leave
another nonanchor component without an isolation body in the same physical domain;
an individual pair move cannot translate that domain's entire movable inventory.
Every candidate retains
exact package geometry and rigidly translated pad/probe targets, then passes the
original placement validator. The generator keeps its fully routed incumbent
until a separately routed alternative passes the final metric guard. It neither
shrinks parts nor substitutes a decorative board for the validated layout.

The top toolbar displays the existing native GWT widgets in DOM popovers,
without cloned controls. The draggable meter and rotary selector delegate to
the same live instrument owner and its guards. Unimplemented functions are
explicitly disabled rather than producing invented readings. Meter movement
changes presentation only and consumes its pointer/keyboard gestures before
the underlying board can interpret them.

The static toolbar TBODY and header shell own horizontal scrollports within the
unchanged112px GWT dock. The positioned toolbar TABLE remains the absolute
meter containing block, outside the TBODY scrollport; native popovers retain
their top-layer owner. The existing bridge-guarded focus listener reveals only
focus-visible chrome controls by changing that local scrollLeft. It excludes
meter/popover descendants and pointer focus, and is removed with the bridge.
No ancestor scroll reset, meter reparenting or board-coordinate change is used.
See [viewport evidence](task-evidence/PCB/viewport-scroll-r1/README.md).

The meter has a per-board WeakMap state (world position and captured-pointer drag
metadata), projected by a read-only `PcbWorkbenchController` presentation seam.
It shares the unmirrored permanent bench camera, not PCB face mirroring or the
Space inspection transform. Its home lies left of the PCB; initial Fit bench
includes case, board and tray. `PcbViewport.fitWorkbench` fits that unmirrored
furniture envelope on either board face. Native widget ownership is unchanged;
explicit overflow release on the GWT dock and layout wrapper avoids clipping.

`BenchInstrumentLayout` derives the case envelope from the PCB outline: height is
the greater of 454 drawing units, 75% of board height and 30% of board width.
Width and separation preserve the original case proportions. The renderer fits
this envelope alongside the PCB; the DOM adapter converts its width to the CSS
case scale exactly once. Drag mapping remains in bench coordinates. This changes
furniture presentation, never PCB realization, seed identity or meter behavior.

Chip context menus offer **View schematic** for the declared regulator, decision
controller, optocoupler and isolated converter packages. `ChipPinout` exposes only
their canonical public package geometry and terminal names. The controller draws
a top-view pinout diagram and accessible pin list; it reads no live wiring,
diagnostic answer or fault state. These packages omit terminal-name annotations
in installed and loose rendering while retaining their physical leads, pads,
reference names and probe targets. Menu callbacks require the current owner,
menu lease, same registered part and its installed/loose state. Both installed
and loose tray chip menus offer the view. The diagram uses the existing component-popup
cleanup owner, including detach/reset; right-click conductive targets still places
the black probe before any body menu can open.

Only its header is a drag handle, with primary-pointer capture/window fallback,
keyboard arrows/Home/Escape, and cancellation on blur/resize/overlay/owner change.
World position survives same-board menu navigation. Camera pan, zoom, resize and
repaint never write it. The meter can leave the viewport and returns to its exact
dropped location when the camera returns. Its scale follows the permanent camera
without a viewport-size cap. Only deliberate header/keyboard movement, explicit
Home reset and a new board's initial placement change its world position.

CSS clip-path in unscaled case coordinates trims paint and pointer hit testing
at the canvas, toolbar and optional bottom drawer boundary. Those presentation
bounds never push or shrink the physical meter. Contact shadows remain where
there is visible bench space. The existing half-visible-PCB pan bound is unchanged.
See `docs/task-evidence/meter-world-lock/README.md` for the focused correction;
the earlier always-visible policy in bench-meter evidence is superseded.

`WorkbenchRelayFeedback` observes actual installed relay contact transitions.
Initial state, private verification and owner replacement are silent. The audio
adapter synthesizes a short mechanical click after a user gesture, respects
mute/background state and cannot affect the solver if audio is unavailable.

## U04 product session and U05 initial difficulty

`PlayerLaunchRequest` is the exact public launch/replay boundary. The current
`tsj-alpha/1/PROFILE/FAMILY/SEED` format transports a canonical signed-long seed
as text; unsupported epochs, families and profiles reject before live mutation.
An explicit exact seed is never substituted. Random launches explicitly call
`PlayerLaunchRequest.random`, which delegates the existing families to
`QuickPlayFamilyRegistry.selectNormalPlayerSeed`. RB15 normal selection is
restricted to `0, 1, 2, 3, 17, 42, 101, -1, 9007199254740993, Long.MIN_VALUE,
Long.MAX_VALUE`. The legacy New control board control uses that same selector.
The legacy interactive button explicitly requests asynchronous generation even
in the developer workbench; startup/verifier scheduling retains its existing
choice. All legacy verification flags are normalized behind `tsjDebug` before
early admission, with the common late dispatch guard retained.
The composed controller's initial random corpus is `0, 3`. The selected seed,
generation descriptor, published owner and replay all agree. Arbitrary procedural
RB15 seeds remain a larger, unqualified space: exact replay may fail honestly
within unchanged routing/time limits. This is not population success-rate evidence.

`PlayerSession` owns menu/preparation/ticket/workbench/retest/results/error
transitions and revocable session tokens. `PlayerSessionController` orchestrates
existing generation, challenge and inventory owners. Generation retains the
previous board until admission; cancellation/error leaves that exact owner
available. Current challenge behavior determines completion. A passed retest
waits for ordinary input-restoration analysis to settle before finishing its
exact owner, result and session token; a five-second watchdog fails safely and
is revoked before completion or successor work. A narrow JSON
projection contains public names, complaint, replay/build identity and real
catalog/loose counts; it contains no fault, private original or proof data.
`PlayerShopCatalog` projects one category per public part type from the current
runtime's registered catalogs. Acquisition requests identify the category and
specification; destination component names are not shopping categories. The
projection chooses an existing acquiring provider and counts real loose identities
without creating another inventory. Installation is a later physical action.
Deduplication includes exact package geometry and the catalog's explicit
specification key; legacy rows default that key to their catalog ID. Display
labels never establish electrical equivalence. Provider-local relay aliases
share their typed relay specification key. Q30 decision parts use the six
immutable fields of the E04 decision declaration as their specification
identity, independently of component, slot, part and inventory identities.
Compatible cross-slot installation retains the source inventory owner and uses
the existing runtime/physical-mutation checks at the destination. NPN boards can have different resistor lead spacings, so their
distinct purchasable fits remain available under one Resistors category. Public
fit labels describe lead spacing without inventing real-world dimensions or
using destination names. Ephemeral specification handles resolve back to the
actual recipe and acquiring provider under the current session/modal lease.
The JavaScript/CSS adapter presents a website-style full catalog with product
cards, category filters and search over those real entries. Purchases update the
actual loose count without rebuilding the active search, scroll or keyboard
focus. Fit labels remain public specifications, not destination selectors.
The adapter presents session states, isolates modal focus and
revokes Shop leases on close/reopen/focus loss. It neither polls simulation nor
maintains another inventory. Neutral tray ordinals come from current runtime
inventory order; private part IDs remain internal.

The same JavaScript adapter owns the local **Report a problem** composer nested
under public **Share pristine challenge**. Its explicit export allowlist is replay,
interpretation epoch, build and screen plus bounded player-entered text. It never
serializes the public snapshot wholesale, private proof, circuit, URL or history.
It selects a read-only preview without clipboard, transport or persistence APIs.
Existing bridge/view listeners retire stale controls; same-view count refreshes
preserve drafts and a new token resets them. Private qualification keeps public
share/report unavailable. Modal focus excludes controls behind any closed enclosing
disclosure, allowing only that disclosure's own visible summary.

The shared solver lease checks use exact integer-valued double millisecond clocks
in GWT, avoiding emulated-long allocation on every nonlinear trial. The JVM uses
its real system millisecond clock. Clock values/deadline sums outside `0..2^53-1`,
nonfinite/fractional values, regression and deadline equality fail closed. This
is only wall-clock bookkeeping: generation, seed and accepted-state identities
remain signed longs; solver samples, steps, check cadence and all time/work
limits are unchanged. The actual compiled A07 and RC gates qualify this seam.

`CatalogAcquisitionProvider` extends the installed mutation adapters with real
loose acquisition. Existing typed inventories allocate identities and actual
CircuitJS backings, bind the existing physical geometry and retain the installed
slot/bindings. All current adapters declare their exact mutation slot and
inventory to the existing `PhysicalMutationScope`. Capacitor, NPN, NMOS and LED
slots own typed attachment capture/restoration alongside the existing resistor,
diode and relay adapters. Failed acquisition restores inventory serial/identity,
canonical and active backings; failed installation also restores bindings,
endpoints and mounting. The NMOS adapter compensates its exact prior fault-path
enable state. Current modification-owner guards reject retained providers even
when the board object is unchanged. Post-commit refresh failures mark the exact
runtime failed rather than pretending that the committed action rolled back.
Normal Shop acquisition
and later tray installation are separate player actions. Resources contain
generic reference material. Versioned browser preferences change presentation
only, with explicit recovery when storage is unavailable.

Purchased parts retain one source inventory and provenance when installed at
another compatible position. `PhysicalBoardRuntime` resolves an ordered set of
empty targets from the exact registered part identity, typed slot, package and
geometry. The typed controllers and mutation scope retain current-owner, power
and instrument guards before writes. Installation changes mount state and target
graph/bindings; removal leaves the same loose identity in its acquisition
inventory. Removal also restores the empty position's generated primary and
auxiliary bindings, component endpoints and typed attachment geometry. Those
construction-time references retain original/fault ownership without claiming a
purchased part after it moves elsewhere. The existing scope snapshots compensate
this restoration on failure, including its explicit empty-slot rebind checkpoint.
The workbench presents public channel/region labels for these targets.
Generated originals keep their existing source-slot restriction because their
original graph/fault bindings are not portable. Eligibility never depends on
which fault was selected. Source-owned resistor stress uses the part's actual
current mount and CircuitJS power, retaining one stress state across transfers.

Temporary resistance/continuity, diode and loaded-voltage stimuli attach with
`CircuitElm.setPosition` to the exact resolved electrical posts. These posts may
fall between schematic editor grid points, notably the relay/control-board net
anchors. Interactive `drag` snapping must never construct a measurement circuit.
The meter still injects its real source/load into CircuitJS and uses the existing
measurement transaction and cleanup; there is no geometry-based zero-reading
shortcut. Compiled off-grid wire, resistor, open-path, diode and loaded-voltage
fixtures check both directions, and the Q15 corpus checks three continuous copper
pairs in both directions on every qualified seed.

`DifficultyAssessment` v2 runs over the complete exact-owner diagnostic receipt
and its admitted physical owner before publication and is included in generation
dependencies. Physics,
tolerances, markings and instruments are identical across profiles. It aggregates
all repair classes, owners and certified solver observations without selecting
the injected fault as an assistance hint. `DiagnosticReduction` searches bounded
adaptive observation choices using conservative tolerance neighborhoods. Its
reading count is the optimum over the certified measurement set; it is not a
minimum over every possible human strategy.

The completed execution trace also counts ordered semantic actions, including
repeats: non-SETTLE observation steps plus repair-start power-off, removal,
catalog replacement, retest power-on and a passed customer retest. These
`legalWitnessActions` certify an actually executed route, an existence/upper
bound distinct from required distinguishing readings. Internal settlement and
cleanup are excluded; a paired meter reading is one semantic action, not a
click count. The current five-action repair skeleton must change with future
provider workflows. Distinct evidence-category depth and declared rail/target
names remain separate descriptive features; neither is a human action minimum
or an independent-domain count.

Initial conservative MEDIUM requires at least two distinguishing readings,
multiple repair owners/classes, and temporal or parallel-path interaction.
The composed controller and registered Q30 multi-rail implementation are MEDIUM
candidates; Q30 is enabled after parent acceptance. The nine synchronous leaf families are EASY candidates even when
they have more packages. Every admission must prove the requested band. HARD
and PSYCHOTIC remain unavailable. Human trials
and the qualified corpus bound the calibration; mathematical counters cannot
establish subjective difficulty by themselves. The current report records
acceptance status, evidence and limits.

The qualified U05 Q60 continuation adds a separate uncalibrated feature path
through the same receipt extractor. An exact nondeveloper RB56 40–60-package
physical owner and trusted cold receipt are required; profile remains null and
cannot satisfy any requested band. The distinct calibration/version1 canonical
contains aggregate counts/ranges only. Explicit `tsjRb56Difficulty=true` on the
existing private verifier collects it after actual current cold admission and
cleanup checks, before any retained player mutation. Factory owner/program
checks do not prove freshness after same-owner mutation; the immediate call
site supplies that scope. Extraction time is separate from generation time.
Native168, actual GWT build41 and compiled168–171 qualify this value-only path
and fresh curated facts. HARD remains uncalibrated pending human findings; normal
version2 classification/output and public HARD/catalog/save gates remain.
The old hold was superseded by Dave's 15:41 UTC all-clear; only modest-host
testing is DEFERRED BY OWNER / NOT RUN.

The resistance-aware refresh uses `Rb56DiagnosticProvider` @3 and its V3
observation template. Every hypothesis receives the same powered DC sequence,
OFF/settlement, three natural-decay waits bounded to one requested second each,
and installed RDA.1–RDA.2 resistance observation. Each wait declares that same
registered mode and pad pair; it advances ten equal bounded segments only while
the actual meter reports WAITING/DISCHARGE, and stops at READY. Other refusals
fail immediately; exhausting a wait never grants readiness. Program version2
canonicalizes this optional predicate; ordinary fixed WAIT behavior is unchanged.
The execution trace records requested natural time actually issued. Owner checks
bracket each readiness query and advance; the real solver retains accepted-time,
deadline and error ownership. `GeneratedDiagnosticObservationExecutor` preflights the
declared registered instrument mode before selecting it; unspecified active tests
keep their conservative admission. Live power, residual and reference guards
still apply. No stored energy is cleared for the observation. The opt-in private
verifier also exports actual numeric/over-range samples and opaque equivalent-
repair ordinals for independent reduction. Over-range exports no hidden number;
normal aggregate output and debug-off privacy remain separate. The owner reports
playing and approves continuation on October23; the current evidence packet
records that feedback without assigning an unreported outcome or strategy.

Physical service preparation stops at the first current-owner REMOVE availability
within its declared work/time maximum, then repeats readiness immediately before
dispatch. The policy canonical identity binds this completion rule. The proof
session counts successful canonical steps; generation stage accounting must equal
that actual count, including exactly one step for a valid warm proof artifact.
The declared maximum remains the preflight reservation and progress denominator.
Early readiness does not skip observations, hypotheses, repairs, retests or cleanup.

Resistance completion is separate from permission to inject again. The adapter's
temporary `ActiveMeasurementSession` validates the same owner, graph contents,
source-control observation, mutation receipt and exact endpoints across the real
CircuitJS transaction, then closes. The controller also checks unchanged selected
mode/probes and pending invalidation. A completed Ω value can remain visible when
post-readiness is only DISCHARGE, alongside a held-reading status; fresh tests still
require full readiness. Other refusals and NaN never become completed readings.
Normal probe, mode, power, topology and reset refreshes clear the cached sample.
Status updates observe natural progress without reinjection, and developer snapshot
capture/restoration/equality include the status. The mode uses its one authoritative
pending flag. No persistent graph lease, hidden solver advance or stored-energy
reset is introduced; CONT/DIODE retain their conservative admission.

## U06 semantic history, session saves and private reconstruction

`PlayerLaunchRequest` remains the pristine sharing contract: the current
`tsj-alpha/5/PROFILE/FAMILY/SEED` identity recreates a newly admitted challenge.
Mutable progress uses the separate `PlayerSessionSave` contract,
`tsj-session/1` with `tsj-session-model/1` and explicit `restart` dynamics.
`PlayerSessionController` owns save/load requests under current session and
modal leases. Its normal history projection contains neutral action labels;
serialized operation identities are consumed by reconstruction adapters.

`PhysicalBoardRuntime` owns `PlayerSessionHistory`. Successful physical commits
record through `PhysicalMutationScope` and the existing modification owner;
input, source and reset commands record at their existing simulator entrypoints.
History starts only after normal publication, and private generation,
diagnostic work and reconstruction do not append player actions. The journal
stores semantic commands and stable identities rather than callbacks or a
second mutable graph. Export bounds history without silently truncating it.
The live journal can continue growing beyond the save cap. U07 qualifies the
fixed inventory/owner workloads below without changing that semantic policy.

`PlayerSessionSave` owns strict, length-delimited parsing, section order,
record populations and current schema/model compatibility. Numeric state uses
canonical IEEE-754 bit hex. Build identity is provenance; compatibility is
controlled by the model/schema and reconstructed realization, rather than a
promise of byte-identical older-build behavior. Unknown, malformed, partial or
unsupported data rejects without a migration reader. Format limits are
2,097,152 characters, 8,192 operations, 96 sources, 96 resistor stress records
and 96 fuse records. These are input limits, not measured long-session or
reconstruction performance guarantees.

`GenerationCoordinator.startSessionRestore` uses the ordinary bounded exact
launch. `FreshGeneratedRuntimeInstallation.Staged` retains the previous owner's
graph and snapshot while it constructs and admits a disjoint pristine candidate.
Only then does `PlayerSessionState.restore` reconstruct that private candidate.
Supplies are isolated while existing provider adapters replay removals,
acquisitions, installations and lead/graph changes; family operation catalogs
apply semantic inputs and reject customer-retest commands. Acquisition results
must reproduce the saved physical IDs and order. Source inventory membership,
original versus purchased identity, cross-slot mounts, formed geometry and
continued serial allocation are checked against actual runtime state.

Final source commands restore each supply's connection and current limit,
including mixed source states. `GeneratedBoardFamilyState` supplies current
input signatures from its owning controls. Resistor service time, accumulated
damage and secondary-open state, plus each physical fuse's heat and blown state,
are restored by physical part identity across installed and loose inventories.
Records must cover the reconstructed population and satisfy their model's
failure constraints. Reconstruction solver steps do not accrue resistor service
damage or fuse heat. CircuitJS still owns all electrical response and readings.

E04 support originals `RREF_LOW` and `RFB_HYST` now own real series secondary-
failure paths in `E04SensorControlModel`. Their sole fixture leads terminate
downstream, and physical preparation replaces those leads at the same public
terminals. These are service-damage paths, not additional generated-fault seams;
the original fault candidates and component identities remain unchanged.

The declared restart mode resets simulation time, capacitor charge, relay
motion and hysteresis through existing element/capability reset owners before
restoring permanent state. Retained loose backing remains in the active graph
and participates in that reset. Imported data carries no solver nodes, matrices,
object addresses, pending events, proof grants or customer completion. Fresh
pristine admission remains historical evidence for the new owner; saved progress
requires a new customer retest before completion.

`PlayerSessionState` constructs an independent canonical final-state signature
from the live owners, not from journal text. `PlayerSessionFingerprint` hashes
that private signature and the exact `PhysicalBoardFingerprint` realization
using synchronous, portable SHA-256 over canonical UTF-8. Export contains
64-character lowercase digests instead of pad/net topology or generated-fault
ownership text. The digest is a consistency check, not authentication or an
authorization to trust imported state. Its canonical input is bounded to
1,048,576 UTF-16 units; malformed surrogate sequences reject.

`tsj-workbench-ui.js` owns local `.tsjsave` downloads and FileReader transport.
It checks current session/modal leases and attached controls before applying a
read, detaches callbacks and aborts pending reads when the view closes, and
revokes task-owned object URLs. Browser files have a 2 MiB byte limit, separate
from the codec character limit. Transport cleanup and delayed-callback coverage
are recorded independently from controller-level stale-request checks.

Runtime identity, binding, geometry and copper-projection audits plus the final
signature comparison finish before workbench attachment. This format supports
only the current pristine copper snapshot; live cuts reject rather than being
migrated by position. Invalid reconstruction and time-budget failures abort
through the staged snapshot boundary; cleanup failure remains an explicit
failure. Reconstruction checkpoints share the existing 90-second job,
640-work-unit and five-second unit limits. A structurally valid file may exceed
those limits and fail before publication. Measured workloads and acceptance
remain in the task report and evidence, separate from these format caps.

## U07 bounded history projection and retained session ownership

`PhysicalBoardRuntime` retains the complete `PlayerSessionHistory` journal.
Routine snapshots expose its count; `PlayerSessionController.historyPage`
copies and projects at most 50 neutral operation labels under the current board,
session token and Main menu lease. The UI fetches only while expanded, preserves
unchanged rows and offers chronological Older/Newer navigation. Closed or replaced
views revoke their callbacks. Saving still consumes the complete journal.

Before private replay, `PlayerSessionState` validates original parts plus every
ACQUIRE/CATALOG command against `PlayerSessionSave.MAX_PARTS` (96). Removal,
installation and reset retain ownership. Shop shares the same existing cap.
The preflight precedes restoration ownership/isolation and all replay commands.
The graph remains the electrical and ownership authority; no parallel cache of
part state or silent journal truncation is introduced.

The developer-only U06 verifier's opt-in U07 workload qualifies 96 total/93 loose
parts and 192 endpoints, repeated mutations, three actual restores, bounded 32-sample
observations and typed over-capacity rejection. Headed production flows separately
qualify 64 purchases with durable restore, Q30's focused eight-part restore, and 100
same-document owner replacements with actual repair/retest. Heap/input metrics
are proxies with frozen budgets, not guarantees of unlimited runtime or explicit
GC reachability. [Evidence, source bindings and limits](task-evidence/U07/README.md).

## U01 viewport and P03/P04 physical planning

`PcbViewport` owns the permanent board camera and the temporary cursor-centered
Space loupe. One immutable forward/inverse projection feeds rendering, target
bounds, markers and terminal navigation. The loupe composes over the permanent
camera without modifying it; release, focus loss, pointer cancellation, modal
entry and controller replacement dismiss it. Tray chrome has its own fixed
projection. The workbench exposes fit, pan, zoom, face selection and public
functional-region navigation. Physical visibility still follows `PcbCopperAccess`;
overlapping pad targets require closer inspection. Diagnostic admission checks
whether each real pad is inspectable through this same resolver, independently
of the initial overview scale. Developer surface fixtures remain separate from
the player catalog and observe existing CircuitJS endpoints.

`CirSim` routes an unmodified Tab key from the board canvas or page body to
`PcbWorkbenchController`. The controller temporarily selects the bottom face
while the key is held and restores the top face on release, focus loss, modal
entry, interaction loss or detachment. The renderer remains the single owner of
face projection, so hit targets and instrument projection follow the visible
face. Tab on a focused control retains normal keyboard navigation.

`PcbPlacementConstraints` carries immutable package access, connector anchors,
public regions, isolated-domain barriers and a versioned physical-policy
selection. `PcbPlacementPlanner` estimates actual footprint envelopes and tries
six bounded outline/aspect variants. Accepted small boards retain regional
packing and weighted-pad refinement. For inventories of at least 20 packages,
the planner uses the same declared graph and region/connector demands to form
bounded functional lanes, place large/edge parts first and leave routing room.
`PcbAccessPlanner` requires every terminal escape to reach one connected free
channel. Final compaction preserves access margins and revalidates the plan.
The workbench envelope can grow to accommodate separate tray chrome; it is not
a fixed constraint on physical board feasibility. RB15/RB30/RB56/RB100 fixtures
are structural qualification inputs, not playable or electrically qualified
boards. The separate RB15_CONTROL family below implements Q15's playable content.

`PcbNetRouter` owns the current single-layer Manhattan search. Typed net roles
and declared external supply/return bindings determine priority. Two bounded
root choices grow trees onto existing same-net copper, preserving explicit
source and terminal identities. All endpoint escapes are reserved before
routing. Each attempt snapshots its immutable pads, courtyards and reservations
once, avoiding geometry copies inside the search loop; no snapshot survives
the attempt or substitutes for live electrical state. The multi-goal Manhattan
lower bound uses the actual minimum step
cost, 2; this is a search lower-bound guarantee, not global tree optimality.
On an unpopulated routing face, exact pad/edge reservation tables avoid repeated
rectangle scans. Initial branches use a 10-per-step lower bound; later branches
use `max(0, 7 * distance - 5)` because existing same-net copper is a goal and its
discounted cost can occur only on the last step. Flat search-state arrays preserve
the existing costs and tie ordering. The selected face must have copper at every
terminal; through-hole leads can route on the solder side beneath top-side bodies.
`PcbRouteCanonicalizer` removes only collinear subdivisions and retains endpoint,
escape and branch-contact witnesses. `PcbRouteMetrics` measures union length,
bends and unique shared length; duplicate copper earns no extra score reward.
Candidate statistics report expansions, raw segments and moves rejected by
other-net occupancy/clearance. Existing legality is unchanged; the bounded P05 scheduler below owns recovery limits.

At the P03 qualification boundary the layout epoch was 11 and dependency
interpretation was v7. The current layout epoch is 18 and the global dependency
interpretation is v17. Dependency
capture includes placement demands, canonical domain barriers, typed net roles
and the route score version, including the declared routing layer. Historical layout artifacts reject through the
existing current-version boundary. Circuit topology, values, fault selection,
measurement physics and repair/retest owners remain separate from planning.

## P05 bounded routing recovery

`PcbNetRouter` freezes sorted stable net/pad requests and typed priority/degree/span
metadata before starting mutable attempts. Each order has private layout copper,
occupancy, reservations and deterministic conflict counts. `PcbRoutingWork` owns
one shared request budget: five orders, two rip-up passes, two victims per pass,
six rerouted-net attempts and one million expansions, with `5*N+6` net attempts.
The existing grid/branch guards and 80-placement generator limit remain finite.
Original and compact placement plans receive separate bounded requests.

Recovery selects actual routed blockers by conflict count and stable ID ties.
Removing a net deletes only exact-owned traces and rebuilds occupancy and shared
clearance halos from surviving geometry. An exact audit runs before and after
canonicalization. Only fully validated connectivity, clearance and quality are
published after a final cancellation checkpoint. Exhaustion leaves output copper
empty; invariant and cancellation/stale/deadline exceptions propagate unchanged.
Immutable work receipts survive sealing/compaction and classified outer rejection.
The generator no longer wraps this scheduler in its former net-order retry loop.

No elapsed-time winner, electrical change, implicit resizing, clearance exception,
new copper layer, factory crossover or negotiated congestion is introduced.
See [P05 evidence](task-evidence/P05/README.md) for the matched frozen corpus,
local-recovery witness, independent occupancy negatives and explicit adverse costs.

## A10 staged generation and publication

The accepted A10 implementation's gates and limits are
recorded in [A10 evidence](task-evidence/A10/README.md).

`GenerationRequest` freezes current native descriptors and caches only immutable
resolved plans in a bounded page-lifetime cache. Every attempt constructs fresh
electrical and physical owners. `GenerationJob` owns canonical candidate ordering,
deterministic work limits, elapsed deadlines, typed outcomes and six-stage receipt
lineage. `GenerationCoordinator` adapts those stages to the existing generators,
CircuitJS settlement, copper/access validators and diagnostic provider boundary.
RB15 resolves its complete board declaration first. A job-owned construction
session tries one placement and up to five routing alternatives per work unit,
before allocating any electrical graph. Its immutable resolved plan retains the
sealed procedural geometry with exact placement/routing seeds. Each hypothesis
materializes a fresh sealed layout container from those coordinate values and a
disjoint electrical/physical graph; no solver state or proof is cached. Cancellation
during routing releases the session and leaves the exact player graph in place.
Other constructors materialize layout alongside the healthy graph; the physical
stage separately qualifies that realization before diagnostic proof begins.
Scenario selection configures and settles its real initial input while the candidate
is private, before dependency capture. The final symptom stage presents that selected
complaint without changing a proved input or leaving analysis pending.
Receipts include the canonical scenario catalog and selected complaint/behavior
metadata, alongside an explicit epoch for selection, predicates and presentation.
Reordering a catalog preserves identity; changing a selected complaint invalidates
publication even when the physical graph remains unchanged.

`FreshGeneratedRuntimeInstallation.Staged` reuses the exact Task41 snapshot boundary
to preserve the original graph while a disjoint candidate is private. Browser turns
yield between bounded observation and repair operations. `GeneratedDiagnosticProofService.Session`
retains only its exact private hypothesis owner between those operations, restores
the main candidate after each hypothesis, and publishes diagnostic evidence only
after the entire admitted population is classified. The global internal-proof guard
is released before yielding; the generation coordinator freezes ordinary simulation
and player input while the private owner is retained. Cancellation restores the
saved player graph and workbench. A separate exclusive production-session lease
persists across yields and incomplete cleanup; ambient verifier proof scopes do
not count as competing production sessions. Each private hypothesis gets separate graph,
adjustable and history containers; cleanup disconnects its actual external source
bindings and deletes its elements before restoring the protected owner.
`GeneratedWork` holds finite provider work: `step` completes one solver operation,
`finish` publishes its completed result without another solve, and `cancel` retires
only its exact owned state. Temporal providers declare their unit counts; the
proof service accounts for healthy, faulted and customer-retest profiles and the
separate guarded completion callback. The customer retest is the repaired-board
check: it runs the repair profile and must pass, so the proof does not run that
profile a second time before it. RC yields at its existing four
solver calls: OFF/.750 s, OFF/.250 s with residual capture, ON/.100 s with early
capture, and ON/.700 s with late capture. Synchronous callers drain the same
provider work. Resumption bypasses ordinary UI solver frames between phases, so
the existing accepted steps and samples remain the sequence oracle. Relay profiles
retain their existing one-unit recipes. The controller owns preparation and retest
work; the diagnostic session owns its repair profile and captured completion.
No active solver permit or partial profile evidence crosses a yield.
An incomplete cleanup retains its exact owner and blocks a successor job. Snapshot
restoration cannot detach a private graph whose disposal has failed; guarded retries
skip elements already disposed successfully.
Observation cursors remain reachable until instrument exit succeeds; cancellation
failure prevents further measurement or sample publication. Closed-session retries
must match the exact candidate, controller and graph before exiting the instrument.
Staged disposal disconnects external sources after cancelling owned temporal work,
because that cancellation may restore the cursor's saved power controls.
The restore boundary makes one immediate cleanup retry during abort; a recovered
one-shot exit failure still fails that attempt and preserves its original error.
Persistent failure retains the cursor for a later closed-session retry.

Runtime budgets for every normal request retain a 90-second cumulative job,
640 deterministic work units and a five-second active operation.
`NORMAL_MEDIUM_EXECUTION@2` binds medium physical admission to that same
90-second limit; a normal request cannot use the private measurement allowance. CircuitJS retains its separate 500 ms accepted-step and five-second
temporal-operation ceilings. The coordinator batches at most 16 cheap units or 8 ms
per turn; an existing synchronous operation completes within its own bound. The
frozen 24-attempt performance corpus still requires each complete serial-reference
attempt to finish within five seconds. Active operation duration and
cancellation-handler cleanup are reported separately from queued input delay; these
are not a universal 500 ms UI-response guarantee.
Temporal executor calls group up to 128 accepted CircuitJS steps to amortize UI
batch bookkeeping. They stop on the same first accepted solver time and retain
every trial/accepted-step ownership, source, finite-value, deadline and event check.
Wire currents refresh at the same point between accepted steps. The one-step API
remains the comparison path for fixed and adaptive timestep regression checks.

`GenerationWorkScope` connects synchronous routing/settlement checkpoints to the
active job and is cleared in `finally`. Routing retries only declared placement or
route-quality exhaustion; registry, invariant and programming exceptions propagate.
Elapsed deadlines stop a job rather than selecting another candidate. Serial execution
uses the same stages and remains available to bounded developer clients.

`GenerationDependencyContext` captures canonical model/source/load parameters, actual
electrical endpoints, power/reference/storage declarations, physical realization,
access, hypothesis and repair inputs. A temporal behavior contributes its typed
identity, fresh-owner initial-state contract, endpoint identities, timing and
classification recipe, and retained healthy references. Current solver time,
capacitor/node voltages and latest transient samples are excluded.
The final publication comparison rejects changed inputs. `GenerationReceipt` binds
all stages to an opaque issuing token and retains values rather than live owners.
Only immutable plans are cached; electrical/diagnostic PASS receipts are never reused
across jobs. Publication requires the scenario and complete proof, attaches the
candidate once, reversibly isolates the retired owner's sources before commit,
and releases the saved original and proof-session references. Quick Play session
validation is inside that transaction; failure restores the previous session too.

## A11 construction-provider registration

Package capability checks use explicit registration and full package equivalence.
They never call a part-aware render provider with a null part. A workbench checks
every materialized part through `PhysicalPartRenderRegistry.requireRenderer`
before attachment/publication. Installed and tray dispatch use that same guard,
which rejects missing providers, mismatched packages and missing renderer results.
Developer surface fixtures request the built-in fixed renderer explicitly.

A11-R1 closes this renderer-contract finding. A11-D1 remains nonblocking coverage
debt: NMOS physical parameters are derived from the validated electrical
declaration rather than independently compared by the physical backing validator.

`ConstructionProviderRegistry` is the immutable type/version authority for seven
electrical/physical construction pairs and two explicit physical device joins.
Its lazily initialized standard entry list also binds controlled contributions,
low-side roles and versioned driver observations. Factories assemble entries
without looking up the registry during bootstrap. Existing lookup facades delegate
to this one surface; entries and package claims are immutable.

Bootstrap rejects duplicate keys, mismatched or missing capabilities, and missing
footprint/render providers. Physical contribution validation and the final
materializer check each consumed package against the registered definition before
mutation. Existing CircuitJS primitive contracts retain exact post maps and model
parameter validation; an unsupported NMOS model label cannot silently select the
fixed NMOS primitive. The registry fingerprint is included in generation dependency
interpretation v5, alongside the selected recipe, placement constraints and actual electrical state inputs.

The alternate NMOS provider reuses the same primitive, TO92_NMOS package and
G/D/S adapter with provider-local 680 Ohm RG, 1.2 V threshold and beta 6.
Generic assembly, routing, materialization, diagnosis, replay and UI add no branch
for that individual provider. Generator epoch 6 identifies the three-provider
selection population. Shared native/compiled conformance checks qualify declaration
consistency; Task49 separately exercises real solver, mutation, proof and customer
retest behavior. Current qualification is recorded in [A11 evidence](task-evidence/A11/README.md).

## P02 physical copper, surface access and current connectivity

P02 and its F1 shared-copper repair are independently reviewed and accepted.
[Qualification and review evidence](task-evidence/P02/README.md) retain the
historical failed attempts and distinguish implementation from publication.

`PcbConductorBuilder` is the physical connectivity authority. It normalizes
Manhattan routes, same-layer contact, shared copper provenance, pad lands and
explicit plating into `PcbConductorGraph`. A logical net label never joins islands.
After all route and pad contacts are collected, supporting-line breakpoint sets
are shared within each segment's coverage on its physical layer. Thus overlapping
source routes emit the same intervals with merged provenance, including when a
late finite-width contact split only one route during contact collection.

Surface pads exist only on their mounting layer; a plated pad joins its two lands.
Vias require contacted layer endpoints. Non-plated holes contribute no conductor.

Immutable graph IDs identify the normalized current realization, not raw polyline
indices or CircuitJS node numbers. Supported subdivision, route insertion order
and view changes preserve identity. Exact canonical realization binding rejects
old cut artifacts after a genuine reroute. Published `PcbBoardLayout` instances
are sealed; construction compaction preserves layer, exposure and hole metadata.

`PcbConductorState` owns immutable current snapshots and a transactional projection
contract. Only verified apply/rollback may publish a new electrical state; stale
and foreign writes reject, and unverified compensation quarantines. Current game
instances deliberately have no live copper-cut adapter and reject metadata-only
cuts. E08 remains responsible for user trace-cut/repair actions and their adapter.
The P02 mutation double is not claimed as real CircuitJS trace-cut gameplay.
E08 stage 1 (2026-11-15): `PcbConductorGraph.Snapshot` also carries player jumpers
(`Jumper`: two pads, identity `jumper/<first>/<second>`, pads in lexical order). A jumper
adds connectivity between the pad junctions it joins and never edits the pristine graph;
cut edges and jumpers are independent. `PcbConductorState.encode` writes the unchanged
`P02-CUTS/1` text when there is no jumper and `P02-CUTS/2` (cut ids prefixed `C`, jumpers
as `J` first-pad TAB second-pad) when there is one, so every state has one encoding. There
is still no live solver adapter, so the game keeps refusing live cuts and jumpers.
E08 stage 2: `CopperRepairController` is the live `PcbConductorState.Projection`, created by
`BoardModificationController` for every board with physical copper. A jumper is one real 1 mOhm `ResistorElm` between
the two pad posts, registered as a runtime generated element and inserted in canonical order, so
the generated-runtime invariant covers it unchanged. It is not an ideal wire because a wire beside a
closed cut or crack switch is a loop the solver cannot run; `PcbConductorProjection.audit` still
counts it as copper. A
desoldered jumper stays registered and the same pad pair reuses its wire. Soldering needs an
unpowered, settled board with discharged storage.
`E08JumperContractTest` proves this on a real
LED board with the meter as the independent oracle.
E08 stage 3: the family `LED_INDICATOR_B` ("Indicator board B", an EASY base family; the name does not reveal the fault) is
`LedIndicatorGenerator.generateTraceRepair`. Its two crackable traces (J1.1 to R1.1, R1.2 to LED1.A) are
series `SwitchElm`s instead of wires; the population is two `TRACE_CRACK` faults plus the R1 and LED opens
as decoys (the normal seed draws one of the two cracks). `TraceCrackFaultEffect` owns the open switch and
the two pads a jumper must join. The fault's locus is `TRACE_SEGMENT`, admitted only for this effect on a
board with copper repair; its one repair is `WorkbenchOperation.SOLDER_JUMPER`, which is now a
fault-clearing repair in `GeneratedActionVocabulary`. A crack is finer than any copper edge, so the copper
graph is unchanged and `PcbConductorProjection.audit` counts crack switches as copper while the solver
keeps them open; `GeneratedBoardVerifier` skips the net-voltage equality only for the cracked net. The
diagnostic proof repairs a crack hypothesis with the jumper (no part removal), so the difficulty witness
expects one action fewer for it. `E08TraceRepairContractTest` proves all eight probe seeds on the actual solver
(open across the crack, audit and invariant, jumper repair accepted by the repair validator), and the
production generation job prepares the board (diagnostic proof included) in the browser.
E08 stage 4: `PcbWorkbenchController.addJumperControls` adds the **Repair jumper** section to the Board view
panel on any board whose `BoardModificationController` has a `CopperRepairController` (two terminal lists,
Solder jumper, Remove jumper, status); `WorkbenchOperation.SOLDER_JUMPER` is also dispatched through
`isAvailable`/`dispatch`. `PcbWorkbenchRenderer.drawJumpers` draws each soldered jumper from the current copper
state. Every committed change is journaled as `JUMPER` (`first pad`, `second pad` in lexical order, `SOLDERED` or
`REMOVED`); `PlayerSessionState.replay` re-solders it through the same controller, the state signature already
covers `PcbConductorState.encode` (`P02-CUTS/2`), and history reads "Soldered a repair jumper."
E08 stage 5 (cuts): `CopperRepairController.cutTrace/restoreTrace` change any `TRACE` edge of the copper
snapshot. `GeneratedBoardVerifier` skips net-voltage equality for nets split by copper, and a desoldered
jumper wire is a declared registered element (`GeneratedBoardInstance.noteJumperWire`). Journal kind `CUT` (edge id, trace key, `CUT` or
`RESTORED`; edge ids are running serials, so the key names the net and both end points and restore rejects a
save whose key does not match the rebuilt board), history "Cut a trace.", and `requirePristineCopper` now only checks that copper belongs to the board.
The player tool is `PcbWorkbenchController.handleCutClick` (armed from the Board view panel; the left button cuts the
visible intact trace under the pointer or resolders the cut ring under it, the right button leaves the tool) using
`PcbWorkbenchRenderer.findTraceEdgeAt/findCutMarkAt`, which only see copper of the viewed side; cut traces are drawn
as two stubs and a ring.

E08 stage 6 (every board): `CopperFabric` rebuilds a board's copper the first time a player cuts or
bridges it, and never before. A generated net is a schematic web of wires, which says nothing about where
the traces run, so the rebuild gives each pad its own solver point holding that pad's lead, cable or
source; retargets the pad's measurement endpoint (`CircuitPostMeasurementEndpoint.retarget`, which keeps
where it was built for validators that compare by identity); and lays one link per pair of pads that the
copper graph joins directly. A cut removes exactly the links the remaining copper no longer provides, so a
branched net splits correctly; joined copper is electrically unchanged. The old wires stay, parked on one
pad of their net. Each rebuilt pad also has a fixed 1 GOhm leak to ground, so a cut cannot leave a solver
island with no reference. A multi-pin part standing in a copper wire is refused.

A rebuilt board can reach states the generated board cannot, and the models answer for them:
`CopperFabric.noteCutGrounds` turns off a rail regulator or decision chip whose return no longer reaches
ground; the regulator damps a Newton step that will not settle and accepts a negative output; the MOSFET
shifts its gate guess with its limited source; the idle averaged converter accepts a small floating
reverse voltage. A wiring that still cannot be solved goes to `CirSim.tripReworkedBoard`: board off,
solver returned to rest as Reset does, a workbench notice, and the job continues. It applies only to a
rebuilt board and does not repeat until a solve has succeeded. Resoldering a cut needs no discharge,
because a cut can strand a charged capacitor.
`E08EveryBoardCopperContractTest` holds every player board to this.

At settled runtime boundaries `PcbConductorProjection` audits actual CircuitJS
post/wire islands against physical pad connectivity. Existing component, private
fault, detachable connection and external-supply owners remain separate. Exact
post aliases are allowed only for physically connected pads. Transient solver
node numbers are observations, never durable correspondence keys.

`PcbWorkbenchRenderer` consumes the current copper snapshot and the shared
`PcbCopperAccess` face/exposure policy. Mounted geometry uses the board-view
transform; tray geometry does not. Covered conductors are not probeable, and
NPTH bounds cannot inherit a neighboring pad's probe halo. The developer-only
P01 SMD fixtures exercise both faces without enabling a player SMD catalog;
U01 supplies the current viewing controls. The P02 verifier dispatch runs from the regular update
cycle after admission is ready, not only from a consumed verification callback.
All diagnostic dispatch and readiness attributes require explicit debug flags.

## P01 bounded physical coordinates and package poses

P01 is independently reviewed and accepted by the owner.
[Qualification evidence and limits](task-evidence/P01/README.md) distinguish the
passing implementation checks from the unqualified Windows test wrapper.

`PcbCoordinateSystem` bounds absolute physical X/Y and rectangle extrema to
inclusive +/-100,000,000 signed integer logical board units. They are neither
manufactured millimetres nor screen pixels. Intermediate displacement and local
extent calculations are distinct from absolute coordinates: a valid movement may
span the full 200,000,000-unit domain. Widened checked arithmetic prevents wrapping.
Workbench/tray display bounds retain their separate role.

`PhysicalPackage` declares its finite allowed rotations and mounting faces.
`PcbPackagePose` owns the common-board-space pose. BOTTOM mounting reflects local X
about half the package width, then applies the declared clockwise cardinal rotation
and origin translation. The inverse subtracts the origin, reverses rotation and
reverses mounting reflection. Terminals keep their names/order. Body, courtyard,
selection/drag bounds, pads, connected/lifted leads, probe surfaces and escape vectors
use that same transform. `PcbBoardViewTransform` is a separate read-only outline-X
reflection for viewing the underside without electrical remapping; U01 supplies the public view control.

Trace arrays and layout envelopes are defensively copied in both directions.
Placed package envelopes, pads/probes/escape tips, traces, outlines, labels and view
inputs/results reject invalid absolute bounds. Compaction builds a complete checked
candidate before replacing live layout maps, preserving the prior fingerprint on
rejection. Aggregate trace lengths use a widened checked accumulator.

Developer-only 0805-style and SOT-23-style packages explicitly declare surface-pad
attachment and four rotations on two mounting faces. `P01PhysicalPoseChecks` uses
an independent affine/literal oracle across all declared current package variants;
`P01PhysicalPoseDeveloperVerifier` tests the maintained render/hit/endpoint seam in
the compiled workbench. Debug-only routing cannot run from normal-player URL flags.
P01 alone does not supply SMD gameplay or layer-aware copper. The local P02
implementation above supplies the accepted conductor/access contracts required
by A10.

## A07 serialized execution, observations and model probes

`CircuitSolverExecutor` is the current entry to CircuitJS analysis and stepping.
Normal UI execution, generated temporal/settlement work, A01 measurement fixtures
and A07 model probes use that boundary. CircuitJS remains the electrical solver;
there is no second live `CirSim`, independent voltage model or worker migration.
The underlying owned methods validate the lease; recursive use of even the same
asynchronous lease is rejected. Adaptive iteration history belongs to the context,
not to the repaint or incremental callback batch.

`SolverExecutionBoundary` identifies owner, graph, generation, mutation revision,
operation and accepted step. A no-work tick may retain an existing sample but
cannot mint a new one. Source connection revisions, graph/reset changes, clock
rebases and failed/nonfinite solves invalidate observations. Full reduced-matrix
results are validated before applying node/current values, including constant
rows. Power-domain and stored-energy readiness share these accepted observations;
a restored timestamp, disabled switch or missing reading cannot prove discharge.

Private proofs detach the player's original element instances under one exclusive
permit. `PrivateSolverContext` uses the existing snapshot for scoped restoration;
it never advances the protected original elements. Cancellation retires publication
and deferred callbacks. Cleanup refuses to restore over a successor graph; cleanup
failure is typed and quarantines only the exact original owner. Same-owner
physical mutations use the separate bounded provider transaction below, not this
private solver snapshot.

Execution distinguishes simulation duration, accepted steps, nonlinear trial work
and wall time. UI slices yield after 8 ms. Short operations and individual step
attempts have a 500 ms wall bound; existing synchronous temporal consumers retain
200,000 accepted-step work and a separate 5,000 ms total bound. Checks occur at
bounded solver boundaries, not by preempting an individual native/matrix call.
The asynchronous path uses a distinct browser timer turn after up to 16 steps/8 ms
and cancels its exact continuation on termination. GWT incremental-command batching
is not mistaken for a browser yield. It exposes measured slice,
yield and cancellation-to-terminal timing. Millisecond-resolution zero is not a
claim of zero physical latency.

`SolverEventQueue` commits ordered events at accepted-step boundaries: ascending
scheduled time, FIFO simultaneous events, explicit startup/reset phase, cancellation
and finite same-time feedback. An event between steps is delivered at the next
accepted boundary; this does not implement sub-step event localization, an MCU,
a display clock, or parallel live contexts.

Non-retaining schematic replacement explicitly retires the solver execution
context when resetting simulation time, even though `readCircuit` reuses the
same element-list object. Reload/import, undo and redo therefore cannot retain
the previous accepted-event clock or scheduled callbacks. Ordinary reanalysis
and `RC_RETAIN` imports preserve the current clock and event queue. The
[compiled lifecycle regression](task-evidence/A07-reload-fix/README.md) exercises
those actual entrypoints; the backwards-time guard is not weakened.

[The A07 evidence](task-evidence/A07/README.md) records real relay, transformer,
diode and switched-converter probes, differential numerical-reference checks,
20/40/60/100-resistor synthetic scaling and current instrument/player regressions.
Scale rows are two fresh-context replicates per size/seed, not cached-context
cold/warm comparisons. Matrix numeric-slot bytes are an allocation proxy, not heap
usage. These probes establish a bounded execution foundation, not playable relay/
converter families, physical Q60/Q100 boards, saturation/thermal fidelity or mains
qualification. A08 physical lifecycle qualification is recorded separately below.

## E01 sources, loads and protection

`LimitedDcSupplyElm` puts a nonlinear series compliance branch inside the actual
CircuitJS voltage source. `LowVoltageSourceModel` declares 0–24 V, 1–500 mA,
0.05 Ohm output resistance, and finite forward-compliance/reverse-blocking
leakage. Newton limiting changes trial convergence only; displayed voltage and
current come from solved terminal values. Generated leaf and composed sources
use this model. Current realization and power contracts declare the implemented
0.25 A nominal limit and 0.05 Ohm resistance; capacity is a separate rating.

`BenchPowerPanel` belongs to one workbench and cancels its timer on detachment.
`CirSim.changeBenchSource` guards the exact owner and settled interaction state.
Each source has its existing real isolation switch; aggregate OFF requires all
sources disconnected. Current-limit changes invalidate observations and retest.
`GeneratedExternalPowerBindings.SavedControls` restores each connection and
current setting during fresh-owner rollback. A POWERED aggregate can contain
disconnected sources; snapshot restoration must not reconnect them implicitly.

`ProtectionFuseElm` accumulates its I²t damage only on accepted steps and retains
a blown state through solver reset. `BoundedExternalLoadElm` is a passive 1–100k
Ohm load with a 24 V/6 W envelope and persistent open failure. The fuse is a
qualified foundation model/fixture; the relay family consumes the external load.
These are bounded approximations, without switching ripple, foldback or a
four-quadrant supply. [Qualification](task-evidence/E01/README.md).

## E03 isolated switched output

`RelayOutputGenerator` composes three independently isolated supplies, a 5 V
relay coil, command input, BJT or NMOS low-side driver, flyback diode, and an
isolated 12 V/180 Ohm load. `RelayDriverProvider` owns device parameters and
terminal order. Representative seeds 0–5 cover both drivers and coil-open,
contact-open and drive-resistor-open faults; Quick Play admits this seventh
family through ordinary healthy/fault/diagnostic qualification.

`ServiceRelayElm` retains CircuitJS's RL coil and approximate contact motion,
with 0.2 H, 125/720 Ohm catalog windings, 0.2 Ohm on contacts and 1 GOhm off
contacts. Both contact leakage currents participate in KCL. Coil posts 3/4
remain electrically separate from COM/NC/NO posts 0/1/2. The model has no contact
bounce, arcing, welding, mechanical delay calibration, EMC or mains claim.
The package is a generic qualified five-terminal footprint, not a commercial
pinout. Normal sources and catalog actions stay within its declared envelope.

`PhysicalRelayPart` retains the original fault in the tray. Its
`ReplaceableRelayCapability` supplies a five-attachment A08 transaction; rollback
restores geometry, endpoints, mount, inventory and canonical graph ownership.
The compatible 12 V coil is a meaningful wrong replacement on the 5 V circuit.
The fixed flyback part has no player removal/lift action. The bounded single-layer
layout uses current package providers, canonical copper and geometry validation;
it does not claim a new general autorouter or larger-board milestone.

`RelayOutputBehavior` owns HIGH/LOW inputs, 25 ms solver sampling and customer
retest. It never reconnects a user's disconnected source. `RelayEnergyReadiness`
requires fresh accepted observations and actual coil current below 1 µA before
active measurements. Through `ActiveMeasurementSettlingCapability`, the meter
allows 25 ms of actual RL settling before reading and another 25 ms after removing
its stimulus; cleanup never resets stored energy to manufacture discharge.

`RelayPowerDomains` declares separate control and load references.
`MeasurementReferencePolicy` rejects DC readings across those domains and does
not treat CircuitJS numerical stabilization as earth. Within a declared domain,
the temporal DC meter reads the accepted live solution (high-impedance observation,
as on existing temporal boards). Unreferenced loose-part DC is unsupported;
resistance and diode tests use real temporary sources. `PowerDomainContractProvider`
lets the current dependency identity capture declarations from either the existing
power assessment or the relay energy/reference owner. The E03 qualification
interpretation was dependency-v7/dump-model-v3; the current global context is
dependency-v16/dump-model-v5. Transient relay current is excluded, while model
parameters and persistent faults remain included. [Qualification](task-evidence/E03/README.md).

## E02 rails and E04 sensor controls

`RailRegulationContract` is a data-only four-terminal rail role: INPUT, OUTPUT,
RETURN and ENABLE. RETURN is the model's explicit local reference; it is not an
implicit global ground. The declared linear and averaged implementations cover
12 V, 5 V and 3.3 V roles. `LinearRegulatorElm` and
`AveragedSwitchingRegulatorElm` both stamp a finite, input-derived Norton output
branch into CircuitJS. In the contract's explicit usable-current and voltage-
tolerance envelope, its declared 0.1 ohm regulation branch remains near the
target; a separate solver-stamped nonlinear current-limit branch bounds shorts
at the declared current. The target follows solved INPUT-minus-RETURN,
ENABLE-minus-RETURN and dropout, so it is not an independent ideal rail. The
linear variant draws delivered current plus quiescent current; the averaged
variant accounts for solved output power at its declared efficiency and never
claims ripple, a switching frequency, or a waveform. `E02FiniteSourceElm` is
likewise finite and serializable. The
three E02 dump types are declaration data captured by the generation dependency
identity, not hidden solver state. [Qualification](task-evidence/E02/README.md).

The shared regulator limits Newton trial-drop movement to 0.5 V on every
branch, including forward current limiting after an enable-path repair. This
convergence bound leaves the operating-point law and voltage envelope intact;
persistent unsupported voltages still fail validation. The model interpretation
is recorded by circuit-dump dependency epoch v6. Interpretation epoch v18
also admits the existing passive 1 Mohm disabled-output leakage in either
polarity, bounded by the declared maximum-input voltage magnitude. Independent
load-line and power checks cover reversed passive stimulus: the output absorbs
energy and draws none from INPUT. This static model envelope does not claim a
real device reverse-voltage rating or a protection diode. Active negative output
and either off-state polarity beyond the absolute envelope remain unsupported.
Interpretation epoch v30 applies the same rule to ENABLE: a negative
ENABLE-minus-RETURN holds the regulator off, and the declared 1 Mohm ENABLE leak
absorbs the reversed passive stimulus within the same maximum-input magnitude.
An ohmmeter on a floating enable node (open pull-up) produces this case; it
previously stopped the board with "Runtime recovery failed".
When a generated runtime fails, the board power button keeps its "Runtime
recovery failed: reload board" label and stays enabled; clicking it reloads the
page. The DC V display reads 0 V below its 10 uV resolution
(`DcVoltageInstrumentMode.DISPLAY_RESOLUTION_VOLTS`); the primary value is exact.
`PcbWorkbenchController.presentBenchInstrument` projects the bench meter with the
viewport's current transform, so the Space loupe magnifies the meter with the board.

`SensorControlGenerator` composes one selected 5 V E02 role with a finite raw
input, sensor source, reference divider and loaded decision output. Even seeds
select the direct threshold/linear-rail implementation; odd seeds select the
hysteretic/averaged-rail implementation. `E04SensorControlModel.DecisionElement`
owns the state boundary and serializes only its stable declaration, never a
latched runtime answer. J1 remains the raw supply boundary, J2 the external
sensor boundary, J3 the loaded output, and U1 maps the E02 four-terminal role to
the TO-220 footprint. The solver-backed decision is U2, a five-terminal visible
control part whose sensor, reference, rail, output and return pads bind to the
same live solver element. RREF_LOW is an external physical divider resistor;
RFB_HYST is an external physical regenerative resistor in the hysteretic
variant only. Both have pads, copper, and service ownership. RBIAS, RREF and
RFB are model-owned passive seams with real physical removal/replacement
actions; U1 is a separately serviceable catalog component but is not an E04
fault candidate. The E04 element census distinguishes mapped components,
external input/output infrastructure, mapped-component internal loads and
board interconnect; an unexplained electrical element is rejected before
physical publication. Post-service validation resolves U1, U2 and each passive
from the currently installed physical part, rather than pinning a slot to its
construction-time solver object. U1's four connections must target the
replacement regulator's exact posts; U2's five connections must target the
replacement decision element; and occupied passive slots must follow the
replacement resistor's current primary/auxiliary bindings while retaining the
board's immutable pad-endpoint oracle. Empty slots retain their canonical
disconnected seam identities. The generic board validator separately enforces
canonical inventory membership and active-graph presence or absence across
remove/catalog/install.

`SensorControlDiagnosticProvider` exposes only ordinary LOW/MID/HIGH sensor
operations, power transitions, and physical passive measurements. Its admitted
population is exactly the three serviceable resistor-open loci RBIAS, RREF and
RFB. Brownout/reference-loss behavior remains a bounded solver operating state
and is tested as such, but missing-supply faults are not silently admitted as
unseparable E04 hypotheses. The normal player flow uses the same public input,
shop, board-power and customer-retest owners as proof. [Qualification](task-evidence/E04/README.md).

## E05 bounded AC, stored energy and isolated references

`E05AcInputModel` declares a simulated 120 V RMS, 60 Hz input with 22 ohms
series impedance; the actual CircuitJS sine peak is `120 * sqrt(2)`.
`SwitchExternalPowerControl` owns both actual source isolation poles and reports
any partially closed source as connected. `PowerInputNameplate.acRms` preserves
RMS/frequency semantics. The developer bench exposes that same marking through
JAC's ordinary component inspector; existing DC nameplates retain their meaning.

`E05ElectricalFixtures` composes real source, fuse, bridge diodes, bulk storage,
bleeder and load elements. The isolated rectifier adds a linear 4 H transformer
with secondary/primary turns ratio 0.1 and coupling 0.999. Its existing backward
Euler integration removes the measured open-primary alternating voltage mode;
the separate reference-only transformer retains trapezoidal integration and its
energy oracles. Backward Euler adds measured numerical damping, with no physical
core-loss or efficiency claim. The diode acceptance contract bounds the published
Shockley-current KCL residual using the analytic exponential remainder under the
existing junction-voltage convergence condition. Neither model changes the global
solver or instrument thresholds.

`E05InstalledFixture` constructs eleven actual packages (JAC, F1, T1, D1-D4,
C1, RBLEED, RLOAD and JOUT) through `ServiceableBoardConstruction`. Persistent
board endpoints and current typed component bindings survive backing relocation.
T1 maps P1/P2/S1/S2 to posts 0/2/1/3 and is visibly fixed and unserviceable. The
bench has no customer family, fault population or normal diagnostic admission.
Its private behavior implements the existing live temporal contract with 5 ms
advances and a 50 us maximum accepted timestep, including while OFF. Actual source,
transformer and timestep parameters bind its immutable temporal dependency.

Immutable per-terminal isolation domains and the transformer package's insulating
body span enter geometry and dependency identity. Only that body may cross the
barrier. Lands, connected/lifted lead metal, trace strokes on both faces, vias,
plated holes and NPTH drills have no exception. Routing and final layout validation
enforce the constraints. Empty declarations, production package admission and the
normal 20-40-part limit retain their existing behavior. These are logical board
clearances, without a manufacturing or equipment rating.

PRIMARY uses PRI_RETURN; SECONDARY retains distinct SEC_B and DC_MINUS references.
A shared isolation region does not join those returns, and a numerical ground
provides no physical earth bond. Ordinary AC/DC instruments measure the active
graph; unsupported references are refused. OFF opens both poles without clearing
capacitor or magnetic state. Active resistance measurements require a fresh
canonical observation and every declared rail below the existing 0.25 V threshold.

`E05InstalledRuntimeVerifier` checks actual installation, both-face target identity,
finite-burden instruments, residual-energy refusal and final readiness. Its RC
comparison follows 50 ms of real magnetic settling. Completion and failure restore
the exact prior owner and separately retire the candidate and temporary meter.
A debug-only 120-second hold exposes ordinary controls plus read-only pad geometry;
a stale callback preserves a successor. Its existing wider debug sidebar keeps
markings and controls visible. Native graph checks, production GWT, compiled
positive/forced cleanup and real visible input are distinct evidence boundaries.
[Qualification, numerical limits and retained failures](task-evidence/E05/README.md).

## Q15 small procedural control board

`Rb15Plan` resolves the RB15_CONTROL intent into sixteen causal packages and
36 terminals before allocation. Independent named streams choose BJT/NMOS output
drivers, RC-filter/resistive-termination support, fault, placement and routing.
The four designs share the same customer HIGH/LOW switching requirement. Exact
signed-long seeds enter the ordinary catalog and `control-board` URL route.

`Rb15Support` owns the 12 V input's fuse, series reverse-polarity diode, 1 uF
storage with a 2.2 kOhm bleeder, 1 kOhm command series resistor, 10 nF driver filter or
100 kOhm termination, and a 3.3 kOhm/red-LED power indicator. These are real
CircuitJS elements. The external 5 V command and 12 V board source disconnect
independently and share a declared return. The external 180 Ohm load is not counted
as a board package. `RelayOutputGenerator` validates each allocation against this
manifest and reuses the existing driver, relay, physical mutation and diagnostic
owners. The original nine-package E03 authored layout remains a separate reference.

The procedural planner uses current package demands, functional regions and
connector anchors. On the single bottom copper layer it selects the first legal
layout from at most 80 placements, with five bounded tree orders per placement.
Retries promote blocked nets; the final reverse/farthest order is independent
of that feedback so repeatedly prioritizing blockers cannot eliminate it.
After the first canonical placements, named streams permute regions, parts and
net/branch ordering. Existing geometry, connectivity, pad access and clearance
validators still qualify the result. Routing statistics include rejected attempts;
the 5-second work-unit, 90-second job and 640-unit guards are unchanged. This is
a sixteen-package family within the small 5–20 envelope, not a claim that arbitrary
boards of every size or topology in that range are supported.

The admitted faults remain drive-resistor-open, relay-coil-open and relay-contact-open.
`RelayOutputDiagnosticProvider` rejects foreign seeds, identities, targets, values
and unsupported hypotheses before construction. Coil replacements must suit the
actual 12 V topology; the mechanically compatible 5 V part is overdriven. Customer
retest checks real HIGH/LOW load voltage and indicator current. A 100 kOhm drive
replacement is a valid NMOS alternative but cannot supply sufficient BJT base
current. Active meters require both sources off, fresh observations, coil current
below 1 uA and capacitor voltage below 50 mV; stimulus and cleanup advance the
actual solver for 25 ms without resetting energy. `Q15SupportChecks` uses detached
graphs and independent ablations to verify every support package's contribution.
The filter capacitor shares the driver pull-down's terminals, preserving its
discharge path even with an open drive resistor and disconnected command source.

## A06 power/reference and operating-state contracts

A06 is implemented and qualified under the owner's direct/solo continuation.
[Evidence](task-evidence/A06/README.md) separates current native, final GWT,
actual compiled and visible-input checks from same-task self-review. No new
independent-model review is claimed for that A06 baseline. The A07 extension is
described above and has its own evidence/review record.

`PowerDomainContract` contains immutable rails, source IDs, resolved reference
IDs, isolation IDs, optional earth/bond permissions, source envelopes, declared
capacity, actual modeled resistance/current-limit declarations, directed backfeed
paths and storage obligations. It is a data contract, not an electrical solver.
`BoundedPowerDomainContracts` projects the current device's already validated
nets, actual source ports and known non-storage primitive set into that contract.
The current family has one explicit joined return; adding unknown physics must
supply its actual storage/reference policy rather than inheriting NONE.

`PowerOperatingAssessment` evaluates control/drive observations and solved rail
voltages. It distinguishes PARTIAL from ALL_SOURCES_ISOLATED and distinguishes
BACKFED or RESIDUAL from DISCHARGED. A disabled source is not necessarily isolated;
all isolated switches do not prove the board discharged. Unknown references,
unknown envelopes/storage, nonfinite or absent samples, stale observation and
unexpected energization fail closed. Source contention and forbidden/unbounded
backfeed are reported. Capacity metadata never claims an implemented limiter.

`PowerDomainRuntimeCapability` belongs to the one installed physical runtime.
It validates exact owner, board and power-binding identities, samples actual
owned solver posts, and now consumes the A07 accepted-state identity together
with source connection revisions to reject stale results after commands, reset,
meter work or owner succession.
`GeneratedExternalPowerBindings` exposes per-source observations; the existing
power controller remains the actual command owner. The capability does not
cache a second live graph or replace inventory/installation state.

`MeasurementReferencePolicy` separates differential admission from physical
Earth connection. Matching text does not join returns; separate isolation
boundaries reject unsupported cross-domain readings. A permitted Earth request
returns CONNECTION_REQUIRED rather than pretending a ground was installed.
`GroundElm` numerical stabilization is not physical earth. The current DC meter
consults the policy through the existing adapter and retains its real loading.
No new scope, arbitrary floating-reference measurement or mains certification
is introduced.

`PoweredProviderOperatingContract` represents supported supply range, brownout,
input thresholds, drive/load bounds and reset/clock requirements. UNKNOWN differs
from NOT_APPLICABLE. Current low-side role selection consumes the applicable
supply and drive requirements; it does not emulate an MCU or synthesize an
unlimited source. Source/rail declarations are captured by current realization
reconstruction. Artifacts missing the new required choices reject before live
allocation; no obsolete reconstruction implementation remains.

`ActiveMeasurementReadiness.combine` is conservative and order independent.
Stored-energy measurements return UNKNOWN for nonfinite voltage/time rather
than silently treating it as discharged. Existing discharge thresholds, physical
capacitor behavior and overlay ownership remain. Real consecutive loaded-DC and
resistance measurements, stale-owner checks and the RC energy/repair corpus pass.
The stored-energy developer proof now establishes actual powered entry and runs
only after its outer temporal verification has returned; production settlement
requirements and attempt bounds were not relaxed.

The A06 baseline used 16 native suites; A07 extends the maintained runner to 17.
Gate A06 selects six compiled
routes: A06 positive/forced-failure/debug-off, current A03 reconstruction, current
Task49 repairs and stored-energy. Actual source/backfeed behavior is tested by
an isolated two-source 1 kohm/1 kohm solver fixture, not by invented meter values.
A07 adds bounded solver-time execution and small numerical-reference/model
probes above; broader model and playable-provider qualification remains future work.

## A05 qualification and current limits

A05 established two independently controlled channels, supply-present support and exact repeated-instance ownership; its historical generator-5 qualification is in [A05 evidence](task-evidence/A05/README.md). A11 advances the current generator to 6 with three selectable low-side providers. The normal URL and visible launch control reach this implementation. The layout and four OPEN resistor fault owners remain bounded; no arbitrary composition, transistor mutation, persistence or Q15/Q60 qualification is implied.

All six selected current Gate A05 routes pass on the final production source; the A05 baseline used 15 Java suites plus independent seed/value/role oracles; A06 extends the current runner to 16 suites. Three manifest cases and current numeric choices agree exactly between JVM and GWT. The strict CLI launcher is not certified by the separate owned visible-browser evidence. Final closure/publication status is in the current report.

## Current design identity and reconstruction

`BlockNamespace.idFor()` is the semantic encoder for the resolved composition.
`BlockRealizationIdentity` records the stable instance key, role, provider and
schema variant. Resolved component, endpoint, pad, local-net, role and port IDs
carry the provider/variant envelope; component-terminal tuples use the same
owner. Collection positions, allocation order and random cursors are absent.
The pure port preflight uses explicitly provisional addresses before provider
selection. Those addresses are not persisted as board/report identities.

`DeviceBusBindings` owns declared device buses and their conductive anchors.
It validates the temporary electrical equivalence partition, then maps each
semantic local net to its explicit bus or its unjoined semantic identity.
External supply/return references permit real singleton buses. Conflicting bus
owners, missing merged-bus declarations and dangling aliases reject. The plan,
electrical spec and BoardNet construction consume this mapping. A lexical union
representative is never the board net ID. Physical conductors, acquired parts,
CircuitJS analyzed nodes and live endpoint ownership retain separate mappings.
Matching immutable IDs never authorizes a different construction attempt.

`RealizationManifest` schema 2 contains the current descriptor, block
realizations, algorithm pins, resolved choices, net/conductor bindings and
actual target identities. Records use deterministic framing and ordering;
seeds retain exact signed-long decimal transport and finite numeric choices
retain exact binary64 encoding. There are no live CircuitElm references,
mutable graphs, solver-node numbers or future saved-program/state envelopes.
The bounded manifest permits 2,048 resolved choices within the unchanged
262,144-character encoding limit; both construction and parsing reject excess.

`A03RealizationReplay` resolves only `bounded-assembler@6`, validates its exact
current recipe and physical choices before mutable assembly, and checks the
captured result again afterward. Retired or unknown schemas, algorithms,
packages or choices reject. The six current leaf families use
`LeafChallengeReplay` with `leaf@1`; no general leaf composition or saved-game
adapter is implemented. Package geometry remains independently at contract 3.

## Provider-owned electrical and physical construction

`ElectricalRealizationSpec` and `ElectricalUnitPackageMap` carry provider
declarations, resolved values, physical units, packages, terminals and explicit
joins. `ElectricalConstructionContext` is the single private allocation and
binding owner. Local providers allocate declared elements within their own
solver reservations. Canonically ordered declared owners receive distinct bounded
coordinate envelopes; allocation order never supplies semantic identity.
`BoundedElectricalDeviceConstructionAdapter` owns external
supplies, connectors, command control and exact cross-provider bridges.

`BoundedGeneratedBoardAssembler` resolves the plan, describes the board, iterates
local provider declarations, completes the device joins, builds the layout and
materializes one runtime. Its failure boundaries are mapping, electrical
construction, layout, registration and validation. It has no historical source-
half stage, fixed-versus-resolved load branch or provider-specific physical part
registration. The current resistive and controlled compositions remain bounded
device recipes. The controlled intent selects compatible NMOS variants or NPN role providers
for two stable channel instances and includes one supply-present contribution.

`PhysicalConstructionProvider` declares nets, package-backed parts, terminals,
nameplates, runtime backing and fault/repair policy. The generic materializer
consumes those declarations in deterministic order without naming the
resistive/controlled families or their source/driver/load nets. Supported
materialization categories remain fixed parts and mutable resistors.

The physical boundary validates each declared component, pad, net and terminal
against the electrical specification and package/unit map. Secondary paths,
attachments and fault backings must match the precise declared component and
terminal relationships; a same-kind element from elsewhere is insufficient.
Plan/spec/metadata and completed receipt/runtime ownership are checked before
physical allocation. Each context issues one canonical receipt; a copied
receipt cannot acquire that context's authority. Runtime provider metadata is
derived from the same validated provider ID, without a separate alias input.
Shared-package mapping has bounded data controls, not a
claim of arbitrary multi-unit runtime support.

Allocation records ownership before potentially failing initialization. A
completed scope must have bound all its units. Abort revokes its receipts and
clears the private registries without touching an unrelated active owner.
Persistent board pads remain on device copper during lead removal; connection
bindings retain their exact canonical endpoint objects. The resistive recipe
names incorrect resistance at R1 with a 100000-ohm effect directly; controlled
RG, RB and RLOAD faults name their real open-switch backing.

## Functional block descriptions and namespaces — Task 44

`FunctionalBlockDescriptor` is an immutable local contribution description,
separate from `TroubleshootBoard`, `GeneratedBoardInstance`, live CircuitJS
elements and physical runtime ownership. It declares a block type/schema version,
stable instance key, typed deterministic parameters (boolean, 32-bit integer,
finite double or text), components and terminals, endpoints, pads, local nets,
roles and ports. Each component terminal has one endpoint; a pad maps an endpoint
to a local net. Unpadded internal endpoints are allowed. Every reference resolves
within the descriptor; an endpoint cannot acquire competing pad/net mappings.

Roles declare required or optional local contributions. Required roles contain
at least one member; optional roles may be empty. A port names a role and a
PAD, NET or ENDPOINT attachment included in that role. These declarations do not
specify runtime connection counts or create wiring. All input collections,
including nested terminal/member lists, are copied into canonical immutable
collections. `BlockContractException` identifies malformed IDs, duplicates,
missing declarations, dangling references, contradictory roles and invalid
attachments with stable codes and field/entity IDs.

`BlockNamespace` owns immutable lookup and ID derivation for one device schema.
Resolved IDs use
`tsj-realization-v1/<device>@<version>/<instance>/<provider>@<version>/<variant>@<version>/<kind>/<local>`.
Provisional preflight addresses use the distinct `tsj-preflight-v1` prefix.
Local IDs match `[A-Za-z0-9_][A-Za-z0-9_.-]{0,127}`; separators, whitespace and
Unicode reject. Terminal tuples are framed when dot-separated local names would
be ambiguous. Duplicate instances fail, and unchanged semantic tuples remain
stable under unrelated inventory reordering. No allocation counter or global
UUID supplies design identity.

Blocks own these local descriptions and ports. Device intent owns proposed
interblock wiring; the assembler owns runtime allocation and net merging. Semantic IDs are distinct from solver nodes, acquired physical-part
identity and owner authorization. `FunctionalBlockExamples` contains only small
NMOS driver and resistor/LED load descriptor fixtures. They create no playable
block or board. Task 45 adds separate electrical metadata at the immutable port
ID/attachment seam used by current bounded composition.

`scripts/verify-current-contracts.ps1` compiles current client sources once and
exercises 57 Java contract suites plus independent seed/value/role equations and
the browser report protocol. Its native tests do not establish solved behavior;
the five-permutation JDK8/GWT build and `verify-a03-browser.ps1 -Gate Current`
remain separate production gates. Explicit generic packages serve developer
fixtures; package-less constructors, implicit geometry projection and duplicate
loose-geometry and board-probe aliases are retired. Local package keep-outs,
their placed projections and physical lead probes retain distinct APIs.

## Electrical port metadata and preflight — Task 45

Task 45 is accepted: focused tests, the final production build, all 55 selected
legacy routes and independent review pass, with evidence reuse and limits in
the [Task 45 evidence](task-evidence/task-45/README.md).

`ElectricalPortContract` separates role, block-relative direction, source/sink
behavior, drive/loading, voltage evidence, reference/isolation, digital levels,
merge policy and required/provided accessibility. Immutable scalar and range
values distinguish known, unknown and not applicable; nominal voltage does not
imply tolerance, capacity, loading or switching thresholds. Constructor checks
reject nonfinite/inverted values, negative current bounds, contradictory level
declarations and missing references. `ElectricalContractException` reports a
stable code and field/entity ID.

`ElectricalBlockContract` binds one electrical declaration to each exact Task 44
port and validates its local reference net. References are scoped by block
instance and local net; matching `GND` labels across blocks do not establish a
common reference. Isolation IDs are explicit device-domain declarations. A
regulator, divider, level shifter, relay or isolation barrier can declare its
input/output port pair with separate voltage evidence. Isolated sides retain
distinct references and isolation IDs. The contract performs no conversion or
internal wiring and makes no claim about an adapter's simulated implementation.

Device intent owns immutable `ElectricalConnection` proposals.
`PortCompatibilityPreflight.check` implements `TSJ-PORT-PREFLIGHT-1` over these
descriptions. Per-call semantic equivalence combines overlapping proposals and
local conductive aliases so that group conflicts and aggregate current demand
cannot hide in separate pair checks. Only explicitly permitted return wiring
with adequate isolation evidence establishes a common reference. Different
isolation domains cannot merge; incomplete reference evidence stays unproven.

Supported source/load groups require one voltage driver, full source-range
containment in each receiver's limits, and capacity covering the sum of declared
bounded loading. Digital/control receivers additionally require adequate LOW
and HIGH guarantees, thresholds and matching active levels. Equal nominal
voltages do not permit multiple driven outputs. Logic-to-analog transfer remains
unsupported even when numerical ranges fit. Open-drain low-side sinking
does not provide a positive supply; pull-up/transfer analysis remains unsupported
in v1. Declared access requirements are checked without claiming later physical
reachability. Wiring an adapter's input and output together is rejected.

Results are `COMPATIBLE`, `INCOMPATIBLE`, `INSUFFICIENT_INFORMATION` or `MALFORMED`,
with stable, canonical connection/port/field diagnostics. Compatibility certifies
only this declared policy, not solver operation, electrical safety or challenge
validity. No BoardNet, CircuitJS candidate, allocator or runtime owner is created
or changed by checking a proposal.

`LegacyInputPortMetadata` reads the existing external-input, pad and optional
nameplate objects into an immutable external-input contribution view. It copies
the actual IDs and nominal values; missing specifications remain unknown.
`LowSideSwitchInputMetadata` is the leaf-owned provider for the existing NPN/NMOS
load/control input mappings. It verifies the separate J1/J2 boundary and assigns
roles without a family switch or numeric value table in the generic checker.
These adapters are callable metadata utilities, not new production admission
gates; existing generators, seeds, electrical graphs and player behavior retain
their current paths. Current bounded composition consumes separate typed providers.

## Challenge description, named streams and leaf replay — Task 46

`ChallengeDescriptor` is an immutable request, independent of a generated board,
solver state or random cursor. Schema 2 binds a signed 64-bit root seed,
generator ID/version, device-intent ID/version, difficulty-profile ID/version,
the existing `PcbGeometryContractVersion`, and complete `GenerationConstraints`.
Its bounded ASCII canonical representation uses sorted fields, versioned IDs
and exact decimal seed strings; parsing accepts field permutations but rejects
duplicates, missing/unknown fields, invalid ranges and noncanonical numbers.
All effective overrides must be represented, even when replay cannot enforce
them. Unsupported schema/constraint encodings reject; referenced versions are
retained as descriptions and resolved explicitly before runtime construction.

`GenerationConstraints` version 1 separates requested count ranges,
parallel/temporal requirements and allowed instruments from Task 41 measured
evidence and admission. Counts cover blocks, components, domains, plausible
physical owners, diagnostic depth, input/power transitions, isolation actions,
temporal samples and purposeful auxiliaries. Instrument IDs use the existing
DC voltage, resistance, continuity and diode vocabulary. Unspecified, exact
zero and an explicitly empty allowed set are distinct. Counts use nonnegative
signed-int encoding bounds, not calibrated difficulty thresholds. Contradiction
checks reject impossible temporal/depth combinations. No difficulty presets,
search, scoring or admission policy is implemented by this value.

`NamedRandomStreams` derivation version 1 uses FNV-1a-64 over length-framed ASCII
fields, followed by fresh local SplitMix64 cursors. Arithmetic is modulo 2^64
with unsigned right shifts on both Java and compiled GWT. Each tuple includes
root seed, versioned intent, device/block scope, stable block key, explicit
concern token/revision and semantic key. `block` and `values` require block
scope; topology, support, fault, scenario, placement, routing and presentation
support either scope. Reopening restarts a stream. Seed inspection never draws.
Selection sorts copied unique candidate IDs before bounded rejection sampling;
empty/duplicate sets reject. A changed eligible population may change selection.

| Version/input owner | Intended effect |
| --- | --- |
| Descriptor schema | Encoding/interpretation only; absent from named seed tuples |
| Generator ID/version | Resolves the replay algorithm; absent from named tuples |
| Device-intent ID/version | Resolves intent meaning and affects its named seeds |
| Named derivation version | Changes the tuple/hash contract for all named seeds |
| Concern revision and semantic key | Affect only that exact scoped tuple |
| Block key | Affects that block scope; optional inventory is never hashed globally |
| Constraints/profile/geometry | Bound replay inputs; do not reseed unrelated named concerns |
| Task 44 namespace and runtime owner | Separate identities; no runtime objects enter the descriptor |

`LeafChallengeReplay` accepts only `leaf@1`, current family intent version 1,
`quick-play@1`, geometry 3 and unspecified constraints. It reaches each current
family directly with the exact seed. All layouts report the current corrected
algorithm epoch 4; package geometry remains 3. The leaf families keep their
existing useful random decision schemes and fault/scenario selection. Named
streams support current composed generation and concern-isolation tests; they
do not pretend to replace leaf randomness. Every reconstruction creates a fresh
owner. Specified unsupported constraints and retired/unknown artifacts reject
before generation rather than selecting a fallback implementation.

The explicit `tsjDebug=true&tsjVerifyTask46=true` route executes the same pure
contract corpus used by JDK8, publishes canonical string outputs and compares
direct generation with parsed-descriptor replay. This debug verifier keeps
a workbench in debug mode, permitting the initial challenge's existing normal
diagnostic admission. Subsequent paired installs use the existing developer
installation scope, real healthy/faulted solver validation and fresh controllers;
they do not claim independent normal admission. Cleanup constructs another
fresh challenge instead of extending same-owner restoration. The developer
diagnostic API exposes deterministic rejection codes and fields. DOM attributes
publish descriptor, reserved seeds, snapshot and parity output only behind both
flags. Normal player pages receive none of these attributes. The
[Task 46 evidence](task-evidence/task-46/README.md) defines
the algorithm, fixed oracle corpus, replay coverage and qualification limits.

## Composition entry runtime boundary

The accepted gate supplies `CirSim.isGeneratedRuntimeSettled()` as the
shared actionability check. It combines analysis, verification, physical
mutation, active measurement, queued power, observational work and failed
recovery state. Workbench, instrument, challenge, power and mutation entries
check their current owner and this state. READY alone is insufficient.
Completed challenges retain their existing semantic operations. Pending work
suspends instrument controls without silently discarding the selected mode or
probes; normal exit still drains the accepted measurement cleanup path.

One-shot repaint requests retain both their originating board reference and
the actual scheduled command reference. Superseded commands discard without
updating a new owner or clearing its newer request. Retained workbench handlers
check the workbench and challenge references. Customer retest publication checks
the originating challenge and request identity, including after reset. The
periodic simulator timer remains simulator-owned.

`PhysicalMutationScope` is the bounded transaction for one mutable physical slot.
`PhysicalMutationIntent` captures its exact board, runtime, slot, installed part,
requested loose part, operation and optional pad/catalog selection before any
write. Admission also requires the current controller, public solver access,
settled interaction and actual external source isolation. `PhysicalBoardRuntime`
owns one exact scope permit; a second provider cannot enter while it is held.

Resistor and diode providers implement the same `PhysicalMutationSlot` contract.
They retain their electrical details: resistor public terminals and secondary
open/stress backing, and diode orientation-aware terminal selection and attachment.
The shared scope does not branch on either part type. Provider installation
capabilities declare their slot and inventory before installation; composition
admission and the structural invariant inspect these declarations rather than
maintaining a resistor/diode dispatch table. Installed controller registration must
match that exact declaration. Intent preparation requires that declared, installed
provider, not an interchangeable wrapper around the same slot. Separate typed
inventory views cannot claim the same mutable storage ID. Other mutable provider categories remain outside
this qualified transaction boundary and are not implicitly admitted.

The ledger covers active graph identity/order, selected primary/auxiliary and
endpoint bindings, connection flags, mounting and attachment geometry, one catalog
acquisition with its registry/serial delta, appended canonical backing elements,
and at most one provider-owned compensator (currently resistor stress registration).
It is not a universal undo log or deep simulator snapshot. Existing loose parts
must already carry compatible geometry before mutation; newly allocated catalog
parts bind their geometry before becoming inventory-owned. Wrong but compatible
resistance values and reversed healthy diodes remain legal repairs with their real
electrical consequences. Original physical faults and secondary damage are not
rewritten by compensation.

Commit validates actual runtime ownership and provider-declared board-pad terminal
mapping. Abort independently attempts the owned compensators, preserves the primary
error and suppressed cleanup failures, and validates the recovered structure. A
stale scope never clears or repopulates a successor graph, including a different
graph object under the same board identity. Incomplete or ambiguous recovery
quarantines the original runtime and cannot publish a successful compensation.
`PhysicalMutationReceipt` contains immutable operation/identity/diagnostic values
and the outcome `COMMITTED`, `COMPENSATED` or `ISOLATED`; no executable callback is
retained. Its validation flag records preparation/structural validation, not an
independent electrical repair verdict. Structural commit precedes normal solver
settlement; a receipt alone does not establish customer function or readiness.

Both providers invalidate customer retest when a committed mutation is published,
then request normal analysis/verification. The double-gated `tsjVerifyA08` route
checks actual resistor and diode operations, partial writes, exact state recovery,
foreign/stale ownership, retained probes, wrong and correct repairs, failed cleanup
and fresh installation. `verify-a03-browser.ps1 -Gate A08` requires the maintained
A08 report reader and its affected routes. Protocol fixtures independently reject
missing/duplicate write-stage evidence and leaked developer results. Qualification
status and evidence live in `docs/CODEX_TASK_REPORT.md` and `docs/ROADMAP.md`.

`FreshGeneratedRuntimeInstallation` requires a distinct candidate with disjoint
mutable owners, including layout/operational/temporal holders, exposed layout
rectangles and trace arrays, and the backing solver elements of operational
indicators. Immutable placement and package geometry may be shared. Challenge
fault bindings must reference the candidate rather than an old board. These
checks precede live installation and cleanup. The fresh boundary also checks
executable behavior, scenario predicates/presentation, operation and retest
callbacks. Capturing scenario factories declare their exact behavior owner;
reordered catalogs preserve that declaration. Board/definition behavior must
agree and diagnostic construction receipts must belong to the candidate board
and bindings. New wrappers cannot launder existing callback identities into a
fresh owner; immutable diagnostic plans and descriptions remain shareable.
Family-state providers also validate their captured behavior, control switch, or
temporal owner against the candidate. Temporal providers validate their actual
endpoint elements and post indices; wrapping a retired element does not make it
fresh. Stateless observation families explicitly capture no board-specific state.
The installation then detaches the original workbench, supplies private graph and
UI containers to the existing installation path, runs the actual solver and
challenge validation, then exposes the settled candidate. On failure Task 41
restores the untouched original owner. Task 41 remains Option A and does not
restore arbitrary mutations to that original owner's physical objects. Nested
fresh installation and current-instance installation reject.
The composition-facing `installComposition` entry rejects unsupported mutable
providers before invoking that publication path. The generic `install` entry
remains available for existing leaf proof fixtures; composed callers use the
restricted entry.

`GeneratedRuntimeInvariant` checks actual board, graph, power, component,
connection, physical slot/part, inventory, provider, stress and selected-fault
references. The settled simulator form additionally checks current controllers
and rejects pending overlays. The structural form is used while the bounded
mutation or fresh installation owns its guard. Immutable package definitions
and established board-side endpoint aliases retain their existing authority.
Component, power and detachable-element owning claims share one identity check.
Installed primary/auxiliary bindings must belong to the exact physical part,
and provider-declared pad terminal names must match that installed part's exact endpoint.

The double-gated developer route `tsjDebug=true&tsjVerifyCompositionGate=true`
executes the compiled lifecycle, partial-mutation and attachment failure corpus.
`tsjCompositionGateControls=true`, also requiring debug, exposes a hold of real
verification for visible pending-control checks. Neither enables Task 47 or
adds a player menu entry. Qualification status and exact evidence remain in the
[gate packet](task-evidence/task-47/gate/README.md).

## Bounded assembly and executable contributions — Task 47

`BoundedAssemblyRequest` binds the current `bounded-assembler@6`, the `resistive-coupling@1`
intent, `developer-canary@1`, geometry 3 and an exact signed 64-bit seed to
explicit block declarations and device wiring. `BoundedAssemblyPlan` resolves
the typed resistor-source/load providers and requires Task 45 COMPATIBLE before
mutable allocation. It rejects altered electrical facts, unknown versions,
changed fixed wiring and unsupported specified constraints. Supported count
ranges must include two blocks, three components (including J1) and one explicitly
joined reference domain. Historical generator revisions reject before allocation.

`ComposedBlockContribution` carries immutable local resistor recipes, endpoint/
pad/net declarations, healthy predicates, observed-current semantics, a local
high-resistance fault and replacement/input/retest requirements. Providers own
no generated instance, PCB, solver element, inventory or fault controller.
VALUES/revision-1 streams use the independent source/load keys and `resistance`;
the device FAULT/revision-1 stream uses `selected-fault`. Exact stable decision
keys map to qualified owners. No qualified ID is sanitized into a local key.

The plan retains semantic local nets and explicit connection provenance. Only
the declared OUT-to-IN and RETURN-to-RETURN connections join the two blocks.
Equal local SUPPLY labels do not join nets. Device buses name the separate
source-supply, loaded-output and return networks independently of union order.
The local fault recipe explicitly declares kind, physical target and effect;
no OPEN wrapper is reinterpreted by version.

`BoundedGeneratedBoardAssembler` constructs one private board, CircuitJS graph,
binding set, physical runtime and generated instance. Per-slot resistor inventory
views use that runtime's single part registry. Its immutable target receipt maps
block owners to actual slots, original parts, provider capabilities, fault and
repair targets; endpoint records retain the chosen actual CircuitJS posts.
Device-owned J1 and a controlled 5 V external input complete the envelope.
The existing package/layout infrastructure supplies its three-component PCB.
No complete leaf generator or hidden child board is used.

`GeneratedFaultLocus` validates current qualified component identities at its
owner boundary. Simple leaf component IDs retain their current grammar.
Qualified terminal/path IDs, wrong namespace kinds and private identity tokens
remain rejected.

`ComposedResistiveDeviceBehavior` executes the local contribution rules and checks
the actual coupled divider. Existing fault effects, physical resistor replacement,
measurement adapters, lifecycle and customer retest remain authoritative. Device
services select the complaint and check restored voltage/current function,
including supported alternative resistor values. Private failures report their
construction stage and cleanup outcome; publication uses the accepted disjoint
`FreshGeneratedRuntimeInstallation.installComposition` boundary.

The explicit developer-fixture diagnostic contract validates identity and owner
metrics while carrying no Task 41 plan. The generated-instance overload accepts
it only with developer-only mode; normal diagnostic admission rejects it. The
normal contract remains distinct. This is a fixture envelope, not a new
admitted player family.

`tsjDebug=true&tsjVerifyTask47=true` runs the compiled assembler's finite proof and
restores the original owner. It publishes a bounded report and terminates errors
with an explicit FAIL marker. A separate literal physical manifest joins raw
board/copper, rendered terminals and actual solver endpoints through the existing
correspondence verifier, including its wrong-mapping negatives. The route adds no
player menu or composed challenge admission. Current qualification and limits are
recorded in the [Task 47 packet](task-evidence/task-47/README.md); Task 48 is separate.

## Repeated controlled-indicator composition - A05

`BoundedAssemblyRequest.forControlledIndicator` uses current
`bounded-assembler@6`, the `controlled-indicator@1` intent and geometry 3.
`LowSideRoleFamily` admits compatible implementations, sorts registration IDs,
and selects independently for `channel-a-driver` and `channel-b-driver` through
instance-scoped TOPOLOGY streams. The bounded device has five contributions:
two drivers, two resolved resistor/LED loads and a supply-present indicator.
Device adapters provide J1 board supply and J2/J3 independent control inputs.
They share one board, one physical inventory and one active CircuitJS graph.
The controlled board no longer uses an authored full-board PCB realization in normal
construction. `PhysicalConstructionMaterializer` projects resolved device owners into
semantic power/channel/support placement regions, marks physical connectors as
edge-only demands, and `BoundedGeneratedBoardAssembler` delegates placement and
routing to `SeededPcbLayoutGenerator`. Connector edge/position, package geometry,
component placement, board outline and routed copper therefore participate in the
seeded physical realization while the same accepted seed reproduces exactly.

The role supports a 4.75-5.25 V supply, active-high control of at least 4.75 V,
LOW at most 0.1 V, a 2 mA control capacity and a 20 mA sinking capacity for a
5-16 mA indicator load. These declarations bound admission of ideal voltage
sources; they do not implement dynamic current limiting. High-side operation
and insufficient base-drive proposals reject before construction.

The NMOS provider uses an actual `NMosfetElm`, 1 kohm RG, 100 kohm gate pulldown,
threshold 1.5 V and beta 10. The NPN provider uses an actual `NTransistorElm`,
2.7 kohm RB, 100 kohm base pulldown and beta 100. NPN drive admission accounts
for worst-case base current and pulldown current. Provider observations check
actual gate versus base behavior, ON current, OFF leakage and the NPN voltage
and current envelope. NMOS G/D/S maps to CircuitJS posts 0/2/1; NPN B/C/E maps
to 0/1/2 through explicit package-terminal declarations.

`ElectricalConstructionProvider.declare` owns the local immutable element,
helper, model parameter, package, terminal and board-endpoint description.
The matching provider constructs from that declaration. Explicit electrical,
physical and observation capabilities are paired in `ConstructionProviderRegistry`.
`ElectricalRealizationSpec` validates known primitive post maps, model/value
requirements and complete package/pad coverage. The device adapter iterates
declared inter-instance joins and external inputs. The generic materializer
checks exact kind and provenance; an unknown kind cannot become a switch.
Removable resistor pads bind to persistent local copper separately from their
detachable attachment wires. Declarations reject a contact backed by its own
attachment or removable component before allocation; runtime validation also
checks the actual separate endpoints and continued backing ownership.
`A03RealizationReplay` captures provider declarations, numeric/model choices,
units, backings, bridge endpoints and actual physical geometry without separate
NMOS/NPN capture methods. Noncurrent generator epochs reject before installation.

Each load resolves one immutable catalog recipe from its own VALUES stream.
`ControlledIndicatorValueSynthesis` consumes the actual request's supply,
control, load and sinking relationship. The catalog permits 270 ohms/0.25 W or
330 ohms/0.22 W at 5% tolerance in the current axial package. Worst-case current
must remain within 5-16 mA, sink capacity has 1.25x headroom, and a 2x power
guard assigns the full maximum supply voltage to the minimum resistance.
The LED model envelope is 1.6-2.0 V. Electrical allocation, physical nameplates,
reconstruction and behavior consume the same resolved values. Catalog
replacement remains available for wrong and electrically valid alternatives.

The support provider contains a fixed 1 kohm resistor and a real LED between
board supply and return. Its powered expectation is 2-4 mA and its unpowered
expectation is at most 1 microamp. It has no selected fault or repair target.
Healthy verification and customer retest include support current and LED
current during all-off, all-on and each independently commanded channel state.
A disconnected support branch fails the device contract.

Named FAULT selection occurs after the healthy composition. The four admitted
owners are each channel's RG or RB and each load's RLOAD, all with a real OPEN
fault backing. Each has its own mutable resistor capability and isolation pair.
RPD, Q1, LEDs, support and connectors remain fixed parts. Provider observations
and `GeneratedDiagnosticExecutionProvider` let the maintained Task41 proof
execute every admitted candidate, ordinary measurements, physical replacement
and retest without adding variant dispatch to admission. The aggregate retest
checks customer behavior and installed part ratings rather than the original
fault answer. Other channels and support must continue operating.

The ordinary `tsjChallenge=controlled-indicator&seed=<canonical-long>` URL and
**Open controlled indicator** button use `installNormalComposition`. Admission
settles a fresh disjoint candidate and completes the real diagnostic contract
before publishing the owner to the workbench. Failure preserves the prior
owner. Shared player controls expose HIGH/LOW for both channels, measurements,
resistor service and customer retest. Power isolation disconnects all three
external inputs; existing stale-work, measurement, reset and replacement
ownership guards remain in force. Labels contain physical markings, while
provider/fault identities remain developer information.

The package-backed layout supports this bounded two-channel population through
the existing board, copper, renderer and probe pipeline, using the current
default axial `SPAN_220` geometry in a repeated placement pattern. It is not a general
router, large-board, multi-layer or arbitrary multi-unit implementation.
Current native, compiled, player and independent-review evidence is recorded
in the [A05 packet](task-evidence/A05/README.md). The retained Task48/49 class
names and historical packets do not define a second supported generator.

## Reference manifests and measurement harness — A01

`A01MeasurementVerifier` is an opt-in developer route owned by `CirSim`. It
installs a bounded 20/40/60/100-resistor ladder into the live CircuitJS graph,
records the existing analysis/stamp/factorization/solve/iteration counters,
checks the solved current and node voltages against an independent Ohm-law/KVL
oracle, and restores the prior simulation owner in every exit path. The route
does not participate in normal challenge admission or player UI, and its
synthetic ladder explicitly reports PCB/routing/diagnostic/playable stages as
unsupported.

`tests/benchmarks/a01-reference-boards.json` contains the architecture-only
RB15/RB30/RB56/RB100 functional inventories. `scripts/collect-a01.mjs` reads the
versioned developer DOM receipt through the existing Browser API and records
viewport/DPR, timing summaries, memory availability and cleanup state. Preview
responses stamp the source, script, served-web and execution-tree digests into
the loaded document; `A01MeasurementVerifier` publishes those values in its
report, and the collector retains them as executed-artifact evidence. A wrapper
exception is retained as nonpassing infrastructure evidence with its terminal,
report, cleanup and error fields intact.
`scripts/a01.py` independently validates manifest allocations, electrical
vectors, cold/warm identity and work counters, frozen budgets, finite timing
totals and traces, receipt identity against both the current source/build and
the served artifact, and explicit negative outcomes. The compact
[A01 evidence packet](task-evidence/A01/README.md) records the accepted pilot,
holdout, forced-failure and debug-off boundaries; it does not qualify routed
PCB or playable large-board content.

## Probe and measurement ownership

`ProbeTarget` describes where a user placed a probe: validity, semantic target
identity, marker position, and resolution to a `CircuitMeasurementEndpoint`.
It does not perform a measurement. `CircuitPostProbeTarget` identifies a
physical target by its owning simulation, live element, and post index rather
than wrapper allocation identity. This lets hit-testing return a new target
wrapper without invalidating an unchanged probe, and leaves PCB pad targets
free to define their own identity later. `CircuitMeasurementEndpoint`
represents a resolvable electrical endpoint, while `CircuitMeasurementAdapter`
owns measurement behavior and the translation to CircuitJS.

Board electrical power is represented independently from CircuitJS simulation
execution. Generated-board power is enforced through explicit external-power
controls, not by changing arbitrary CircuitJS voltage sources. Power OFF means
electrically isolating the external supply connection; it is not equivalent to
setting a voltage source to zero. `BoardPowerController` only reports a board
as electrically unpowered when an attached generated-board control actually
enforces the open state. External isolation infrastructure belongs to the
simulation backing, not to the logical PCB component model. Future active meter
modes require this electrically enforced UNPOWERED state.

Active measurements run through an `ActiveMeasurementSession`. The adapter
validates probe targets and board-power requirements, then closes the session
through `finally`. Resistance measurement uses a temporary $1 V$ DC source in
series with a $1 kOhm$ internal resistor. CircuitJS solves the resulting
current, and the meter derives $|V/I| - 1 kOhm$ from that solve. The temporary
elements are not board metadata, export content, or undo/redo history; they are
removed and the original graph is synchronously reanalyzed and solved before
the transaction completes. Removal, reconstruction, queued power, and final
time synchronization have separate exception handling. The original failure
propagates with later cleanup failures retained as suppressed exceptions.
Queued power is applied only after the temporary elements are absent from the
element list, voltage-source index, and node links, with a valid restored
solver. If restoration fails, the real external inputs are disconnected,
solving stops, the latest power request remains pending, and the visible power
control requires a board reload. The temporary intermediate point is
allocated deterministically from occupied CircuitJS posts, so it cannot connect
to either probe or an existing circuit endpoint. A temporary $1 TOhm$ resistor
connects the black probe node to a separate remote ground point, giving the
solver a numerical reference without directly grounding either DUT terminal.
The reference is removed with the other temporary elements. Developer
verification records its solver nodes and current: it requires the remote ground
node to differ from the black-probe node, limits reference current to $0.1\%$ of
a measurable test current, and limits open-circuit reference leakage to $1 nA$.

Resistance results are demand-driven rather than calculated from a draw pass.
They are invalidated whenever CircuitJS requests reanalysis, when either probe
changes, when OHM mode is entered, or when board power changes. This makes board
replacement and future topology mutations such as removals, replacements,
lifted leads, jumpers, and trace changes invalidate the cached result through
the shared reanalysis path. After normal graph analysis completes,
`InstrumentController` consumes one pending resistance refresh only when OHM
mode still has two valid probes. Internal measurement cleanup does not enqueue
another refresh, preventing an analyze/measure loop. Invalid probes are cleared
as part of invalidation and show the mode-specific OHM placeholder. A power
request during an active measurement is queued until the temporary overlay is
removed and the normal solver state is restored.

RB56 instrument admission now receives the registered `InstrumentMode` identity
through `InstrumentController`, `CircuitMeasurementAdapter` and the actual `CirSim`
resistance entry point. Exact `RESISTANCE` can measure exposed board pads and
supported installed-part leads with proven current mappings and an admitted common
reference. A physical lead maps through its current slot/terminal/connection binding
and must still be connected; lifting it cannot silently alias it to PCB copper.
Exposed board pads remain copper targets even when a part is absent. Unknown or
cross-domain references and opaque converter terminals remain refused. The runtime
power/residual API remains separate; continuity, diode and mode-unspecified queries
retain their conservative admission. There is no nominal-value resistance shortcut.

The existing1V/1k temporary source solves the entire connected graph, so parallel
paths and nonlinear/polarity behavior affect the apparent resistance. Its finite
sampling interval is not a global DC-equilibrium guarantee for arbitrary stored
energy. Meter excitation can leave real energy requiring natural decay before
service; cleanup never resets stores. The display adapter marks readings longer
than12 characters for compact LCD typography, restoring normal type on shorter
values. It changes presentation only.

Every player-visible U02 DMM voltage result, DC and AC alike, uses a temporary
passive `$10 MOhm$` `ResistorElm` between the red and black probe endpoints.
`MeasurementReferencePolicy` runs before that element is installed, so a
cross-reference pair cannot be bridged even briefly by the meter burden.
`CirSim` installs the burden, solves the actual CircuitJS graph, samples
`$V_{red} - V_{black}$`, and synchronously restores the canonical graph. This
lets a floating lifted lead acquire its real meter-loaded voltage without
deriving anything from board metadata or expected topology. The input resistor
is never board metadata, export content, or undo history.

The finite burden uses a narrow passive-voltage transaction: it has the normal
exclusive solver ownership and `finally` cleanup, but does not inject a source
or invoke the active-instrument residual-energy settling policy. Resistance,
continuity, and diode measurements continue to require their existing active
source, power-isolation, and residual-energy protections. `InstrumentController`
requests an immediate DC refresh for a probe, topology, part-location, or power
change. It also retains a non-reference, available DC result under the shared
bounded reacquisition policy: after another 50 ms of accepted solver time, one
later passive DMM transaction is eligible. The accepted-step callback only
queues that update; `CirSim` drains it at the outer post-callback boundary, so
a DC refresh cannot recursively reinsert a meter from a solver callback.
Reference refusal/unproven and unavailable outcomes retire rather than poll;
the next valid lifecycle change owns their replacement. Ordinary repaint remains
unable to create a measurement transaction.

### Reference-aware voltage and solver-time instruments — U02/U03

`MeasurementReferencePolicy` remains the first differential-voltage gate. A
cross-reference result is returned as the typed, nonnumeric
`VoltageMeasurementResult`; neither DC, AC nor scope can turn it into a false
earth-referenced value. Numeric results carry a declared finite range and map
overrange, unavailable, reference, sampling and arithmetic outcomes explicitly
instead of retaining an earlier display.

`AcVoltageInstrumentMode` uses that same real `$10 MOhm$` burden for every
capture; there is no ideal/live-voltage exception for a U02 DMM reading. It
acquires a bounded 50 ms solver-time window, requires 16 samples spanning at
least 40 ms with no gap over 2.5 ms, and retains at most 8,192 samples. A
shorter or inadequately observed capture is nonnumeric (`WINDOW RMS`), never a
plausible RMS number. AC RMS is AC-coupled: the timestamp-weighted mean is
removed before RMS, so DC offset is not silently reported as AC. Retained valid
probes schedule at most one further 50 ms capture after the next 50 ms of
accepted solver time. DC and AC share that eligibility policy, while AC alone
uses the bounded 50 ms sample acquisition itself. The callback merely queues
the bounded passive transaction for the post-step boundary; it neither measures
recursively nor lets paint, wall-clock cadence, or a UI frame advance CircuitJS.
Probe removal, power, topology, owner, graph, and mode changes retire the
pending acquisition state.

The declared 200 Hz AC bandwidth has a separate observed-content qualification,
not just a sample-rate assertion. Timestamp spacing is first checked for
acquisition adequacy. The AC analysis then derives mean crossings from the
accepted CircuitJS samples. For a numeric declared-band result it needs three
alternating crossings and compares same-direction crossings (one full observed
cycle) with the 5 ms period at 200 Hz. A linear crossing time is not treated as
exact: a bounded, four-neighbor monotone PCHIP refinement supplies its local
sample-bracket uncertainty, including the represented precision of that
bracket's endpoints. Each candidate full period is lengthened by the paired
uncertainty, then the upper median requires a strict majority of repeated
conservative periods to be below 5 ms before the meter reports `BW RMS`.
This avoids both a finite-window mean's biased half-cycle and one uneven
accepted interval falsely rejecting a clean near-cutoff sine. If no refinable
complete period remains, the result is nonnumeric rather than exact-zero
uncertainty.
No component/source-frequency metadata is consulted. This is a deliberately
conservative repeated-content qualification rather than an analog filter model:
it does not claim to detect waveform content that the accepted samples did not
reveal, nor does an isolated short interpolation estimate alone establish a
bandwidth refusal.

`SolverTimeObservationService` is the sole temporal publication boundary. Each
differential subscription has bounded staging and committed rings tied to the
current solver owner and graph. It samples only accepted solver steps, publishes
staging only when the enclosing execution operation completes, and clears both
old and partial data on cancellation, failure, power/topology/owner invalidation,
stale endpoints, unsubscribe, or graph replacement. UI repaint never creates a
sample. `SolverTimeWindow` enforces increasing finite solver timestamps and
retains only its fixed-capacity chronological history.

`SignalMeasurementAnalysis` is pure timestamped-window math. It evaluates
minimum samples/duration, largest accepted gap, voltage range, sample-spacing
adequacy, and (for AC RMS) observed-content bandwidth independently before
reporting a result; its trapezoidal mean and squared-linear-segment integral
support irregular solver steps. Frequency comes from interpolated mean-crossing
periods, never component metadata or UI frame time, and rejects
Nyquist/bandwidth failures rather than drawing a plausible alias.

`OscilloscopeInstrumentMode` is a one-channel, passive high-impedance consumer
of that service. It has four timebases, five voltage scales and rising/falling/
either-edge triggers. Selected probes are kept separately from the active
subscription: missing probes show `SCOPE: PROBES`, while selected probes rejected
by reference policy show `SCOPE: REF?` and create no subscription. Subscription
generations force a rebind after topology, power, owner, graph, or endpoint
change. The scope declares no input bandwidth: the timebase sets history length
and sample spacing, and the spacing check rejects aliasing. The 200 Hz declared
bandwidth belongs to the AC voltage meter.

Trace validity is independent of periodic-frequency success. A qualified DC
capture draws its real horizontal trace with `NO SIGNAL`; a valid one-shot can
draw with `FREQ?`; a periodic trace may additionally show timestamp-derived
frequency. `WINDOW`, unsafe `GAP`, `BANDWIDTH`, `ALIASED`, `OVER RANGE`, and
numeric failures remain explicit rather than invented. The renderer breaks a
polyline at an unsafe accepted-sample gap, never interpolating a false trace or
advancing CircuitJS from draw. The double-gated
`tsjDebug=true&tsjVerifyU02U03=true` temporal fixture temporarily isolates the
normal LED board, adds a real non-owned CircuitJS source, and snapshots/restores
the exact graph, power, probes, instrument state, and solver ownership on every
completion path. Its optional `tsjTemporalVisualHold=true` inspection interval
is bounded to 15 seconds and then uses that same cleanup path; it is not a
player route or an alternate simulation owner.
The larger bounded history makes the smallest 1 ms/div span useful at fine
steps; unsupported longer spans honestly remain `WINDOW`. The scope never
advances the solver from a draw pass.

### Two-channel scope — U09

This replaces the one-channel description above. `OscilloscopeInstrumentMode`
owns two channels on the same observation service, so both traces carry the same
accepted solver timestamps. The black probe is the ground of both channels: CH1
is the red probe and CH2 a third tip that `InstrumentController` holds and places
with a left click while the front panel selects CH2. CH1 minus CH2 is computed
only at shared instants. AC coupling subtracts the mean of the retained capture;
it is not a modelled coupling capacitor. `ScopeInputLoads` puts a 10 MOhm resistor
in the live solver graph between each admitted tip and the ground clip, repositions
it on the probes' current posts before every analysis, and removes it with the
probe, the channel or the scope. It is not a board element: the generated-graph
audit recognises `ScopeInputLoads.Load` and nothing else extra. No input
capacitance is modelled.

A held capture is a copy of both channels and survives only while the two
subscriptions it came from do: moving a probe, power, topology, owner or graph
changes discard it. The trigger uses the newest matching edge that already has
80% of the screen behind it. `ScopeScreen` is the immutable picture the
controller paints; the mode owns no canvas. The GWT compiler may rewrite
`!(a >= b)` as `a < b`, which changes the result for `NaN`; do not seed a maximum
with `NaN`.

Component-side detachable bindings continue to resolve to the physical part
currently installed in a slot. `ResistorSlotController` retargets those
measurement endpoints together with the attachment wires during installation.
A `ComponentLeadProbeTarget`, however, captures the installed physical-part ID
and component-side endpoint at hit-test time. It remains valid only while that
same part is installed and the lead remains physically exposed, and target
identity includes the physical-part ID. Removing or replacing the part therefore
clears the old probe instead of silently migrating it to another resistor in the
same R1 slot. The component-side endpoint supplied by the current connection
binding is authoritative; target validation checks that endpoint's membership in
the installed physical part rather than inferring polarity from board-pad or
terminal-name equality. Board-side pad endpoints remain fixed and physically
distinct, including for reversed polarized LED and diode installations.

Continuity is a policy over the same simulated resistance transaction, not a
separate connectivity shortcut or stimulus. CONT uses the temporary $1 V$ /
$1 kOhm$ CircuitJS resistance measurement, shares its power-off gate and final
state validation, and reports continuity only when the finite solved resistance
is at most $50 Ohm$. A `ContinuityFeedback` abstraction owns browser-audio
resources; the controller owns only the requested continuity state and visible
`BEEP` indicator. Browser audio is prepared only by meter/probe user gestures,
is idempotent, and may fail silently under autoplay restrictions. The visible
indicator remains authoritative. Topology, probe, mode, board, and power
invalidation clear continuity feedback immediately; normal post-analysis
refreshes recompute it once without draw-time stimulation.

Active stimuli share a narrow `ActiveMeasurementStimulus` transaction in
`CirSim`. The transaction owns temporary-element installation, overlay state,
analysis/solve, result sampling, `finally` removal, normal graph restoration,
queued power application, generated-board verification resumption, and solver
cleanliness checks. This keeps resistance and diode electrical behavior
separate while preserving one cleanup and final-state path.

## Unlimited Resistor Catalog

`ResistorReplacementCatalog` contains immutable, non-physical E12 resistor
specifications. Its 73 ordered `+/-5%` entries span $10 Ohm$ through $10 MOhm$;
catalog entries own no CircuitJS element, physical ID, location, or probe
target. Catalog selection alone cannot mutate the electrical graph or appear in
the physical tray.

`PhysicalResistorPart` remains the electrical and measurement identity. Only
the faulted `R1_ORIGINAL` exists at generated-board initialization. A successful
`installNewFromCatalog` allocates a monotonically numbered physical ID, distinct
`ResistorElm`, independent terminals, and a new nameplate. The fresh element is
allocated from unoccupied simulation post coordinates, registered once in the
generated instance's canonical ownership vector, then inserted once into the
active graph before the R1 attachment bindings are retargeted. Rejected catalog
installations happen before allocation and therefore leave serials, inventory,
the graph, and slot state unchanged.

The Replacement Catalog UI creates new physical parts while the Parts Tray UI
only presents loose parts that have been removed from R1. Installed parts are
not tray targets. The tray pages loose parts three at a time; drawing,
hit-testing, selection, and loose-lead geometry share the same current-page
slice. Changing a page clears an invisible part selection. After 43R-4C, a
loose probe target captures the renderer's projection epoch: an off-page target
is invalidated and cleared from the instrument, while its stable physical and
electrical endpoint identity remains unchanged. Returning to the page requires
a fresh target object and never revives the old target.

R1 removal remains an electrical mutation transaction: both detachable
connection bindings are removed while board power is electrically isolated,
then the installed part is marked loose and the slot clears. A fresh-browser
native event trace confirmed one `Remove component` click targets only its
handler, removes both R1 bindings, and creates one loose original part; the
earlier lead-lift observation came from a stale post-initialization browser
interaction context rather than a partial removal transaction.

Diode test is an independent active measurement rather than a continuity or
resistance policy. Its temporary CircuitJS overlay is a $3 V$ finite-compliance
source and $1 kOhm$ series resistance, limiting a short to approximately
$3 mA$. The source is oriented so the red probe is electrically positive
relative to the black probe. After CircuitJS solves the unpowered graph, the
meter samples $V_{red} - V_{black}$ and source current. It displays a finite
voltage only for finite results with at least $10 uA$ current and a diode
voltage below the $2.95 V$ compliance threshold; otherwise it displays `OL`.
Direct shorts remain valid approximately-$0 V$ results. DIODE shares the same
power gate, invalidation, post-analysis one-shot refresh, and queued-power
cleanup as other active modes, but never prepares or enables continuity audio.

`TroubleshootBoard` owns stable board identity. `BoardComponent`, `BoardPad`,
and `BoardNet` use durable string IDs; a `BoardNet` is the TroubleshootJS
electrical identity, not a CircuitJS analyzed node number. `BoardPad` connects
physical component/pad identity to a board net. Generated-board metadata
declares its external power inputs explicitly.

`GeneratedBoardInstance` also owns immutable physical/nameplate specifications
for the generated board. A `ResistorNameplate` records a component's nominal
resistance and tolerance, and a `PowerInputNameplate` records a nominal input
voltage. Generators derive these values from the same selection used to build
the initial CircuitJS elements. Renderers and contextual panels read only this
metadata for printed labels, values, and resistor color bands; they never
inspect a live CircuitJS element to infer a marking. The nameplate is therefore
stable when a user lifts/removes a component or a future fault changes effective
simulation behavior, while CircuitJS remains the source of truth for actual
electrical behavior and measurements.

Player-facing identification deliberately does not expose all nameplate
metadata. Original resistor panels show the physical type, installed/removed
state, and `Markings: Color bands` rather than nominal resistance; removed
original parts retain an identity and the same rendered bands without a
numeric label. The replacement catalog and a known installed catalog part may
show their catalog value because that is an intentional selection, while
developer verifiers may inspect exact original metadata. Ordinary contextual
text, attributes, and generated complaint descriptions follow the same privacy
boundary.

Resistor-band rendering follows the stable component ID from each
`PcbComponentPlacement` (including a tray component) to its
`ResistorNameplate`, then through `ResistorColorCode` semantic tokens to local
renderer CSS colors. Four-band encoding supports only finite, positive,
integral, exactly representable `+/-5%` values; it rejects values that would
otherwise be rounded or truncated to a different printed resistance.

PCB geometry is a separate rendering layer. `PcbBoardLayout` contains the board
outline, component placements, pad placements, traces, and parts-tray geometry,
and references only stable `BoardComponent`, `BoardPad`, and `BoardNet` IDs.
It does not contain CircuitJS elements or analyzed node numbers. The
`SeededPcbLayoutGenerator` consumes the declared logical board and produces
a single-copper-layer layout for the LED indicator, diode-protected indicator,
dual-parallel-indicator and RB15 control-board families. Electrical qualification
remains mandatory before publication. It does not
choose components, nets, faults, meter readings, or repair outcomes.

The generator uses a deterministic seed stream. `PcbPlacementPlanner` derives
six bounded outline/aspect candidates from actual package, courtyard, escape
and access demand. It packs declared domains and functional regions, reserves
inward-facing connector anchors, then refines positions against the existing
`TopologyPlacementGraph`. Two-pad links retain their stronger attraction.
For a provider-selected `MEDIUM_BOARD@1` candidate, the generator ranks six
placements by electrical span, region and connector locality, corridor
obstruction and normalized area before routing at most three with the existing
one-face router and then the P07 fuller two-layer router. A successful
one-face route remains preferred unless the two-layer quality improves
materially. This candidate is structural; by itself it does not relax P09
normal admission or constitute final normal admission. The current catalog
registration is a separate identity
boundary; Q30's provider plan records the selected policy with its exact placement
and routing seeds, while the normal physical token and full diagnostic proof still
gate publication.

The Q30 provider now carries the actual five-candidate fault population.
`Rb30Behavior` owns active-channel sensor operations and the two- or four-condition
customer function recipe; readings come from live CircuitJS endpoints.
`Rb30DiagnosticProvider` declares 17 or 37 DC observations and exact hypothesis
replay using the sealed medium layout. `Rb30Generator` keeps generated resistor
fault switches separate from component-bound secondary damage paths, so a
removed original retains its fault while replacement uses the existing
physical service owners. Scoped relay and decision adapters retain their
individual slot ownership. Output connectors declare their external load
harnesses so service construction preserves the actual 180 ohm CircuitJS loads.
`Rb30Generator` installs `PowerDomainRuntimeCapability` on that same physical
runtime using the resolved `Rb30PowerDomains` contract, board and power bindings.
The capability validates current-owner reference and active-measurement readiness.
Known paths exposed to CIN/C5, optional C12 and relay energy require voltage
observations through discharge: RAW12, FUSED12, the supply/enable/reference/
indicator and channel drive/coil paths, plus filtered or hysteretic sensor paths.
OBSERVATION_REQUIRED declares an energy exposure, not a capacitor on every net.
FUSED12 retains that obligation whether optional C12 is present or absent.
Unrelated sensor nets and isolated load-domain nets remain NONE; unexplained
voltage there remains UNKNOWN. Current finite residual samples on declared paths
yield DISCHARGE without altering the real graph or the 0.25 V active-meter guard.
The contract canonical value is part of exact diagnostic preparation/cache
identity. Control and load returns remain separate reference domains.
Q30's optional relay service predicate checks all five live board pads against
their local control/load returns and the installed target coil current. It
retains the strict 50 mV / 1 uA boundaries while allowing isolated upstream
capacitors to retain charge. The default E03 whole-board discharge predicate
and instrument energy checks are unchanged. Live repair-status queries only
observe the current graph; explicit retests and temporal profiles drive the
complete active-channel recipe. `Q30ServiceDeveloperVerifier` exercises those
production observations and workbench operations; it issues no D01 admission
receipt. `PlayerFamilyCatalog` now catalogs eleven entries: the nine synchronous
leaf IDs from `QuickPlayFamilyRegistry`, the composed controlled-indicator ID, and
`RB30_CONTROL`. Its versioned `PLAYER_FAMILY_EXECUTION@1` declaration binds each
family to its profile, execution policy and physical-admission identity. The
catalog entry is registration state, not a normal publication receipt; the
Q30 normal-player entry is enabled after parent acceptance. The plan-4 provider supports
procedural 20–40-package declarations and retains explicit 33/35/37 regression
fixtures. Structural coverage is distinct from electrical/physical admission
and normal cold-corpus timing; acceptance retains the documented host and corpus limits.

Normal-medium qualification has a separate `GeneratedPhysicalAdmission` seam.
`MediumBoardNormalAdmission` binds an accepted bounded P07 route to immutable
board declarations, exact seeds and geometry, supported footprints, exposed
copper, two-face probes and the existing 48-via limit. It retains no mutable
owner or graph. Fresh installation and diagnostic structural validation call
the attached physical contract; owners without one still use unchanged P09.
Physical eligibility is separate from D01 proof and final player publication.
The production D01 service still requires normal, disjoint hypothesis owners.
`Q30DiagnosticAdmissionVerifier` and `Q30CoordinatorQualificationVerifier`
exercise private staged normal owners and restore their predecessor; their
schema-2 reports record `registered=true`/`normalCatalogRegistered=true`,
`normalAdmission=false` and `playerPublished=false`. The current provider uses
the bounded service-readiness policy described below; the physical owner still
checks real residual voltage and coil current.
The D01 verifier advances both cold and warm construction through the registered
family's `ConstructionSession`, one advance per timer callback. It binds the
result to the resolved plan identity and abandons unfinished route work on
failure or cleanup. This keeps long routing work observable without changing
the construction algorithm or the diagnostic proof and cache contracts.

`StagedFamilyCapability` is the typed family-owned construction boundary.
`PlayerFamilyCatalog` registers the capability separately from normal-player
eligibility. `GenerationRequest` selects it by family ID and retains only its
opaque resolved plan; its job-owned session delegates routing, accepted-route
construction and realization identity. `Rb30PlayerFamilyCapability` owns the
RB30 plan, canonical plan/route identity, medium admission and constructor.
Private qualification uses the same provider and construction semantics through
`forFamilyQualification`; no RB30 plan or route type enters the generic request
or coordinator. Board-owned silkscreen metadata carries the multi-rail title.

Registration and valid request identity do not grant normal publication.
The catalog's enabled projection supplies the menu, while registered identities
remain available for private qualification and structural/replay contracts.
The coordinator checks normal eligibility before canceling a predecessor and
again before publication, alongside the actual physical admission. Q30 is
registered and enabled. Small/composed requests retain
`SMALL_BOARD_EXECUTION@1`; medium requests use `NORMAL_MEDIUM_EXECUTION@2`.
Both are limited to 90,000 ms, 640 shared units and 5,000 ms per unit.
`DifficultyAssessment` v2 still derives the selected profile from actual proof,
including owners, readings, repair classes and legal witness actions.

The separate `QuickPlayGateDeveloperVerifier` can supply an instance-scoped,
one-shot P09 negative at the coordinator's PHYSICAL phase. It first validates
the real candidate, then submits a detached layout copy with width 2049 to the
same envelope predicate. The invalid copy never replaces the candidate layout.
Only its verified `SupportedEnvelope.Rejected` becomes a retryable job rejection;
ordinary launches supply no callback. Debug and active-verifier guards apply at
start and execution, and owner release clears the callback. The report labels
this controlled negative separately from the natural population and records
original geometry, private ownership, retry identity and cleanup.

`Rb30Plan` version 4 independently selects one or two complete sensor/output
channels, separate direct, shared direct or shared hysteretic references, and
functional support: entry capacitance, 5 V/12 V indication, 100-nF sensor filters,
isolated output indication and a 5 V bleeder. Optional output indicators return
to the load domain; control return is separate. Every raw sensor input retains
its 1-kohm pull-down because the external source cannot sink feedback current.
Named streams isolate channel/reference/support choices from existing driver,
fault, layout and routing derivations. Over-ceiling support combinations resolve
through a bounded canonical enumeration of valid flag vectors at minimum Hamming
distance, with a named tie stream. There are no count-specific seed recipes.
Absent-channel support bits reject. The resulting package range is 20–40;
support storage remains declared and FUSED12 stays observation-required even
without C12. Old 33/35/37 shapes are explicit independent regression fixtures.
Replay epoch `tsj-alpha/4` identifies the changed interpretation; earlier epochs
reject before launching or changing a live board.

`RelayDriverProvider` supplies the selected transistor's typed specification
under its actual component ID. Q30 registers QA/QB before physical ownership
is completed; the shared `ServiceableBoardConstruction` adapter then provides
the existing NPN/NMOS inventory and mutation capabilities. Provider model values,
packages and CircuitJS post maps remain authoritative. Removal disconnects the
three lead wires while retaining the loose part's solver backing for probing;
installation retargets those wires to the selected replacement.

The Q30 healthy recipe owns its declared CircuitJS adaptive step settings;
existing installation/proof snapshots restore the predecessor's settings on
cleanup. The device recipe uses the original 5-us maximum and 50-ps minimum.
The 25-us trial failed the regulator input envelope and was rejected. This configuration
enters the temporal dependency. It does not change shared models or work budgets.
An input restore advances time only when the recipe actually changed that input.
The temporal recipe v3 declares three profile/retest work units for one channel
and five for two channels, covering every input condition plus restoration.
Each cursor unit advances at most one 30-ms observation, with the same synchronous
callers draining that cursor. It captures the graph, mutation receipt, power,
external controls, sensor commands and solver settings; stale work cannot restore
inputs or repower a successor. Private qualification uses normal play's explicit
customer-retest completion rule. Its complete five-hypothesis D01 declaration is
230 units for one channel or 390 for two; direct non-explicit proof also charges
the completion profile. All five fault hypotheses remain required. The single
channel relay hypothesis targets KA; the two-channel hypothesis targets KB.
A private coordinator measurement entry requires an immutable qualification
request, debug scope and an active verifier before canceling or changing work.
It can select a 90–300-second job limit for private measurement while every
normal production request retains 90 seconds. All retain 640 work units and a
five-second unit limit. Its value-only proof cache is separate from the ordinary
cache; scope is rechecked before private publication. The verifier retires both
cold and warm probe owners, restores its
predecessor and clears the measurement cache. Reports identify this measurement
mode and record actual job, route and proof-operation timing separately. These
reports do not qualify a production deadline or register normal content.

The isolated `tests/qualification/q30-scale-acceptance` package snapshots the
current source and applies the existing test-only authorization overlay outside
the checkout. It exports actual Java plan identities and all prospective
candidates before evaluating the frozen plan-4 corpus. Cold jobs use ordinary
asynchronous scheduling, a fresh ordinary proof cache and the unchanged normal
limits. Receipt readers distinguish terminal capture, admission and cleanup.
The obsolete manually advanced normal-acceptance debug entry is retired; the
isolated overlay is not part of shipping source or catalog eligibility.

Normal Q30 provider v4 retains the preceding provider's replacement of five
unconditional discharge waits per hypothesis
with a generic provider-declared service policy. After power-off settlement,
five charged units check availability of REMOVE for the exact installed part.
Only an unavailable operation advances CircuitJS, by at most 50 ms per unit;
remaining units recheck without advancing. The workbench repeats its existing
physical guard at dispatch. The policy and its limits enter the dependency
identity; providers without a policy retain their existing proof path. The
cursor captures current owner, graph, physical part, source controls, solver
recipe and mutation receipt, and retains failed cleanup for an exact retry.
After the healthy full-input proof, the profile drives all active sensors LOW
before fault application, then HIGH for fault verification. This establishes a
real electrical initial state for the regenerative variant: opening RSA after
it has latched HIGH can otherwise hide the fault at a HIGH-only observation.
No decision state is reset directly. Developer settlement uses the shared
ready-and-settled boundary; native contracts mirror both preparation callbacks.
The staged developer service verifier binds its timer work and failure cleanup
to the exact owner, graph, challenge and modification controller. It uses the
production observation cursor and physical capabilities, with explicit absence
of relay lead lifting. The retained developer sidebar is widened for its real
controls. Ordinary CircuitJS UI stepping remains active. Q30 retains its 0.1 ms
additional live increment while any actual source switch is connected; once all
external sources are isolated, its family behavior advances the same transient
in bounded 5 ms slices. Explicit input profiles retain their full 30 ms interval,
adaptive solver step bounds and work budgets. Both live intervals are immutable
temporal-dependency parameters, independent of the current source-control state.
This scheduling does not reset capacitors, add discharge paths, alter the 0.25 V
active-meter guard or grant readiness from wall time. An open DREV can leave the
optional fused-input capacitor charged; an open REN leaves the slower real 1 MOhm
regulator-input leakage path. Pending OHM/CONT and DIODE readings retry when the
actual readiness reaches READY with both probes present, then use the existing
temporary-source transaction and cleanup. Powered, stale and residual states
continue to block injection. The isolated-capacitor repair-to-readiness player
flow is outside the accepted UI10 scope; Q30 normal admission is now enabled.

The generic P07 router retains its queue, net/branch position and path publication
across bounded 32,768-operation slices. The synchronous entry drains the same
session. Medium construction returns between slices through the existing
generation work boundary, charging every advance without resetting the job clock.
Placement candidate order, branch/search budgets, via caps and the canonical
statistics format remain unchanged; historical frozen-corpus equality and compiled
timing qualified that slice refactor.
The layout-15 correction preserves P05's nearest-to-reached-pad scheduling on
P07's priority and degree passes. The existing reverse-priority pass uses lexical
branches for non-return nets, retaining a distinct branch tree when nearest-only
routes block later escapes or violate route quality. Typed return nets keep
nearest scheduling on all three passes: long lexical return branches can exhaust
the unchanged per-branch search cap. Every net retains its lexical root and
sorted-ID ties. A branch joins the reached set only after its complete copper
publisher finishes. Net order, placement candidate order, validators and all
budgets stay fixed; rejected escape-channel candidates remain rejected.
The route geometry change is identified by the layout epoch in request/cache/
manifest identity; public replay text keeps its existing schema. Frozen original
plans 8, 4, 10000 and 10 and the independent nearest spatial/tie fixture cover
the correction. Focused success does not qualify the full cold cohort or normal
publication; layout-14 cold evidence does not qualify this changed source.
Via-fit checks use the branch-owned, ID-ordered hole and bounds snapshot described
above. The next branch refreshes it after the preceding path publisher completes;
there is no persistent second hole index. Other callers retain the snapshot getter,
and path-via budget checks use the owner's allocation-free hole count.

`PcbAccessPlanner` requires every escape to reach one shared free channel;
final compaction preserves access margins and revalidates those constraints.
Stable IDs such as `R1.1`, `LED1.K`, and `D1.A` are copied into the resulting
placements regardless of their coordinates. Current generated leaf packages
retain horizontal presentation; declared connector variants select the legal
inward escape. Physical planning does not consume the selected fault.

`PcbComponentPlacement` now keeps both a body keep-out and a larger routing
courtyard. The courtyard covers the mounted body, lead span, pad neighborhood,
and readability margin. The A* router and `PcbBoardLayout` validator block all
copper from that courtyard except the exact endpoint pad's explicit escape
corridor. This is intentionally stricter than universal through-hole PCB
manufacturing practice: TroubleshootJS keeps unrelated copper visible and
probeable so the player can understand the topology instead of losing a trace
under a component. Same-net copper may still merge, but a same-net branch that
does not terminate on a component cannot use that component's courtyard as a
shortcut.

`PcbNetRouter` uses deterministic coarse-grid A* with typed net priorities,
two bounded root choices and successive branches onto existing same-net copper.
Each branch retains its source identity and starting pad; a branch ending on
a trunk has a physical contact witness instead of an invented ending pad.
The actual minimum edge cost of 2 bounds its multi-goal Manhattan heuristic;
the router makes no claim of globally optimal trees. All endpoint escapes are
reserved before routing. The router and `PcbBoardLayout.validateGeometry` use
the same narrow corridor semantics, so copper may leave an exact pad through
its legal lead direction while the component body remains forbidden.
`PcbRouteCanonicalizer` removes collinear subdivisions while retaining escape,
endpoint and branch-contact witnesses.

Copper uses the shared `PcbTraceRules` contract: rendered traces are 9 pixels
wide, unrelated nets require 6 pixels of visible soldermask, and their
centerlines therefore must be at least 15 pixels apart. The router inflates
existing copper occupancy by one coarse grid cell in every direction, blocking
different-net adjacent or diagonal cells during pathfinding. Same-net copper
may intentionally re-use its own clearance cells, and its A* step cost is
lowered when it joins an existing same-net trunk. Validation independently
measures every unrelated horizontal, vertical, corner, and perpendicular
segment pair against the 15-pixel minimum, so the rule is not inferred from
the drawing alone.

Each candidate is validated for component/pad coverage, stable net and
endpoint identity, board bounds, body keep-outs, routing courtyards, legal
escape edges, body/pad overlap, Manhattan segments, route detour/bend limits,
silkscreen collisions, unrelated crossings, and minimum copper clearance.
After routing and silkscreen placement, `PcbBoardLayout.compactToContent` finds
the bounding rectangle of courtyards, pads, copper, and labels, translates the
geometry consistently, and derives the final outline with at least 26 pixels
of edge margin, increased to retain declared access demand. The parts tray is
excluded from this calculation. Candidate quality includes unique copper
length, bends, detour, connected-pad distance,
component spacing, board area, unused area, courtyard utilization, silkscreen
fit, and same-net reuse. `getCompactnessMetric()` is an explicit procedural
quality signal; the verifier rejects obviously sparse boards without pretending
to be an IPC design-rule check.

Placement and routing are retried with a bounded deterministic attempt derived
from the same seed. Seeds choose among good topology-aware alternatives rather
than deciding whether a layout is valid. A failed candidate is never replaced
with disconnected decorative copper.
`PcbLayoutDeveloperVerifier`
proves repeated seeds 0, 2, and 3 have identical fingerprints and that each
pair has at least two meaningful differences across outline, component
placement, and routed copper. It also directly regresses the seed-3 LED
cathode endpoint case that previously entered the LED body. It additionally
checks courtyard coverage for resistor and diode footprints, compactness and
edge margins, the parallel multi-pad nets, and the absence of copper
intersections with courtyards except legal endpoint escapes.

Silkscreen reference and connector-net labels are generated as collision-aware
layout objects rather than fixed renderer pixels. Before cropping or attaching a
packing receipt, `SeededPcbLayoutGenerator` plans the original four-position ink on
a transient `copyForCompaction`. The original physical candidate must be unsealed,
ink-free and receipt-free. Connected-lead clearance is deferred only on that
planning copy. A sorted generator-local vector repositions overlapping labels,
reserving every other label and preserving the exact complete occupied envelope.
Nearby grid nudges precede body-row alternatives and the bounded grid fallback.
After validating the complete plan against bodies, pads, top copper and connected
leads, the generator installs each immutable label once on the original candidate.
The planning copy is discarded; it owns no new electrical state and introduces no
layout move/remove API or post-receipt geometry edit. Text, style, dimensions and
target identity remain unchanged. This prevents a clearance fallback from adding
remote green space and reranking otherwise unchanged routed candidates.
`J1.1` and `J1.2` retain
stable pad identity while rendering a positive/negative connector cue and
seed-dependent voltage text. The parts tray remains a separate workbench
rectangle outside the board outline and all board components, pads, traces, and
silkscreen. `PcbBoardLayout.validateGeometry` rejects board/tray intersection,
and `positionPartsTrayDisjointFromBoard` provides the shared placement invariant
used by fixed and procedural layouts. The browser verifier's geometry bridge
is read-only and only enabled by an explicit developer query; normal input is
still dispatched through real CDP mouse events. Its CDP receive window is
bounded independently from the route timeout so a slow diagnostic response
cannot masquerade as a routing algorithm.

The normal-player loose-parts projection uses `PartsTrayViewport` at the
canvas bottom. It maps the same physical part identities and package geometry
into horizontally scrollable screen cells; developer fixtures retain the
disjoint layout tray as an independent oracle. The DOM handle and scrollbar
control only opening and scrolling. During a part drag they pass pointer input
through to the native canvas, including the crossing of the handle, while the
GWT controller updates the drawer's drag state at press and release.

`BoardSimulationBindings` maps stable pad IDs to resolvable
`CircuitMeasurementEndpoint` instances. CircuitJS element/post references are
valid current schematic bindings, and resolve dynamically after reanalysis.
Current schematic probes continue to use `CircuitPostProbeTarget`.
`BoardPadProbeTarget` identifies the active generated-board instance and stable
pad ID, resolves electrically through `BoardSimulationBindings`, and asks the
current PCB renderer for marker geometry. `ComponentLeadProbeTarget` also keeps
the generated-board, component, and pad IDs, but captures the exposed physical
part and its declared component-side endpoint. It does not follow later slot
retargeting. Neither target persists analyzed node numbers. Both PCB and
schematic hit testers feed the same generic probe-selection path in
`InstrumentController` and converge through `CircuitMeasurementAdapter`.

`GeneratedComponentConnectionBindings` adds the mutable physical-workbench
boundary without changing a `BoardPad` or `BoardNet` identity. Each detachable
lead records a persistent board-side endpoint, a distinct component-side
endpoint, and one owned CircuitJS connection element. The board side remains
probeable when the lead is lifted or the component is removed; the component
side remains available for out-of-circuit measurement. Bindings reject shared
connection elements and endpoints not owned by the generated graph.

`BoardModificationController` is the sole graph-mutation owner. It can lift or
reconnect one declared lead, remove every declared lead for a component, or
restore them. It mutates only the declared connection elements, is idempotent,
requires the exact installed generated board with no active meter overlay, and
requires actual electrical power isolation. A mutation requests normal CircuitJS
analysis, so active instruments invalidate and refresh through their existing
path. Generated verification always checks graph/connection structural state;
it runs family healthy-behavior checks only once every detachable lead is
restored.

Expected user-safety rejections use `BoardModificationRejectedException`.
`PcbWorkbenchController` turns only that typed rejection into the inline
power-off guidance; structural and other unexpected mutation errors are not
misrepresented as user-safety failures.

Component physical state is derived explicitly from all declared lead
connections: `INSTALLED`, `LEAD_LIFTED`, or `REMOVED`. Reconnection inserts a
detachable element according to the canonical generated-element vector rather
than appending it, while structural verification counts occurrences and checks
relative order. Connection validation requires a detachable element to bridge
distinct persistent-board and component-owned endpoints, rejects removable
board-side endpoints, shared pads/elements, and external-power infrastructure.

`PcbWorkbenchController` owns view-specific hit testing, component selection,
and a generic contextual action panel. Actions are derived from declared
connection bindings and are disabled while board power is on. Normal rejection
uses inline feedback and never mutates the graph. `PcbWorkbenchRenderer`
renders logical state without modifying copper geometry: pads and traces remain
fixed, a lifted lead gains a visible air gap and component-side target, and a
removed component moves to the parts tray with probeable leads. CircuitJS keeps
running and solving behind this view. Generated boards use the PCB workbench by
default; `?tsjDebug=true` and all legacy circuits retain the schematic renderer
and upstream controls.

Generators are seeded so a seed reproduces a board's topology, values, and
simulation placement. `GeneratedBoardInstance` is family-agnostic: it couples
board metadata, owned CircuitJS elements, stable family/topology IDs, generic
component bindings, external-power bindings, and its
`GeneratedChallengeBehaviorContract` without exposing a topology-specific API.
The contract represents the healthy, faulted, and functionally repaired phases;
`GeneratedChallengeBehaviorAdapter` delegates those phases to the existing
family-specific `GeneratedBoardValidator`, `GeneratedFaultValidator`, and
`GeneratedRepairValidator` implementations. Component bindings map logical
`BoardComponent` IDs to one or more live `CircuitElm` references. External
power bindings map logical `ExternalBoardPowerInput` IDs to one or more backing
elements, leaving room for a future source-isolation control without assuming a
`VoltageElm`. Generated pad bindings use CircuitElm/post endpoints, never
analyzed node IDs. Family-specific electrical expectations therefore remain in
their validators while the generic board verifier consumes the shared contract.

Generated circuits are installed only through the controlled `CirSim`
installation boundary. Generated-board verification is requested after
installation or reanalysis and runs once only after CircuitJS has analyzed the
circuit and simulation time has advanced; paused simulation leaves the request
pending rather than treating unsolved current values as a failure.

URL-gated meter lifecycle verification also waits for a generated challenge to
reach `READY`. `?tsjVerifyMeter=true` exercises the normal PCB hit-testing and
left/right probe path. On challenge routes, `?tsjVerifyResistance=true`
delegates to the same physical-board lifecycle checks. Resistance verification
has explicit not-started, running, passed, and failed terminal states, so a
deterministic pass or failure is not retried by later generated-board
verification cycles. The lifecycle verifier covers both lifted-lead directions,
component-lead versus board-pad isolation, retained DC readings and power
transitions, one-shot refresh counts, repaint stability, physical-part target
invalidation, and final solver restoration.

The first faulted challenge is selected with `?tsjChallenge=led&seed=<seed>`;
the corresponding `?tsjFixture=led&seed=<seed>` route remains a healthy
fixture. `GeneratedChallengeController` advances only through solver-gated
verification: `PREPARING_HEALTHY` validates the closed, powered generated
board; it then applies its selected fault, requests another CircuitJS analysis
and time advance, validates the resulting symptom in `PREPARING_FAULTED`, and
only then enters `READY`. This is not a UI timer or an assumed settle delay.

`GeneratedFault` is immutable challenge metadata (stable ID, type, target
component, circuit family, selection seed, and—when applicable—healthy and
effective values). `GeneratedFaultEngine` builds explicit compatible candidate
bindings instead of leaving fault setup inside a family-specific validator. Its
CircuitJS-backed effects model a series open path, an incorrect resistor value,
or a parallel diode short; connector/open-path effects are represented and
filtered out when the current family has no compatible repair primitive. Each
generator clears every candidate, selects deterministically from compatible
candidates using the challenge seed, retains every candidate's private
simulation element in the canonical generated-element ownership, and applies
only the selected effect. LED and parallel families currently select seeded
resistor-open or resistor-incorrect-value challenges. Normal diode challenges
deterministically reject the diode-short candidate and select diode-open;
`generateForDeveloperVerification` plus `tsjDiodeShort=true` intentionally
retains the solver-backed short route for developer verification.

`GeneratedFaultBinding` owns the private CircuitJS implementation, while
`GeneratedFaultController` is the only code permitted to apply or
developer-clear it. Private switches are not `BoardComponent`s, PCB pads,
placements, nameplates, or external-power controls. A declared binding may be
the component-side endpoint of the target's detachable lead, preserving two
valid outer terminals for in- and out-of-circuit measurement without giving
internal fault infrastructure a physical board identity. Incorrect-value
effects mutate the real `ResistorElm` value and restore the healthy value when
cleared; short/open effects alter the real solved graph.

Faulted verification keeps generic ownership, topology, pad, net, and
physical-modification checks active, but does not apply a healthy-current
family assertion while the intentional fault is active. Family fault
validators now verify the selected meaningful symptom for open, incorrect,
and short effects, while repair completion remains the shared solver-backed
functional predicate. Fault application never changes printed resistor
markings, physical part identity, stable IDs, external power bindings,
undo/redo state, or board geometry.

`GeneratedComponentOperationalStates` is a small runtime adapter from stable
component ID to solved LED current. It answers two questions: whether an LED is
lit (at least 1 mA, used by validators and complaints) and how brightly the
installed package glows (U08). The glow is CircuitJS's own logarithmic LED curve
in 12 steps, zero for reverse current and below 0.2 mA, so a job whose indicator
"does not light" shows a dark LED. Loose parts are unpowered. Only the lens
colour changes; geometry, probe targets and printed state do not.

Task 32 adds the immutable generic `GeneratedScenario<T>` representation and
`GeneratedScenarioCatalog<T>`. A scenario owns stable scenario and complaint
IDs, the player-facing complaint text, an internal `GeneratedObservedBehavior`
semantic, and a compatibility predicate. The predicate reads the live solved
CircuitJS elements; it does not map a `GeneratedFaultType` to a string and does
not create a second simulator. Family generators contribute scenario catalogs
through `GeneratedScenarioLibrary`, while `GeneratedChallengeDefinition` owns
the catalog rather than loose complaint strings. `GeneratedChallengeController`
selects a compatible scenario only after healthy validation, fault injection,
and solver-backed faulted validation. A failed compatibility selection leaves
the controller out of `READY`, so the normal service ticket cannot race ahead
of electrical truth. The parallel scenario describes unequal branch behavior;
diode-open describes a dark indicator; the developer-only diode-short scenario
describes the solved higher-current/bright behavior and is not part of normal
player generation. Scenario selection uses an independent stable seed stream
and therefore cannot perturb topology, values, or PCB layout.

Normal players see only the selected validated service-ticket complaint. Fault
identity, target IDs, values, observed semantics, and expected measurements
remain outside the player UI. Developer-only `tsjVerifyChallenge=true`,
`tsjVerifyParallel=true`, and `tsjVerifyDiode=true` verify the lifecycle and
scenario/solver agreement; `tsjDiodeShort=true` enables the explicit diode
short route.

All active meter modes use the same physical polarity convention: the red
probe is the electrically positive test terminal and the black probe is the
electrically negative terminal. OHM and CONT share a $1 V$ / $1 kOhm$
CircuitJS stimulus wired with the same source orientation as the diode test;
the resistance formula still uses current magnitude only when deriving a
magnitude. DIODE is a distinct $3 V$ finite-compliance meter function, so a
forward-biased diode may yield a high finite OHM/CONT resistance without
meeting the $50 Ohm$ continuity threshold.

Generated challenge orchestration is family-agnostic. Family generation owns a
small scenario catalog and an immutable `GeneratedChallengeDefinition`.
A definition contains stable challenge identity, family/topology compatibility,
selection seed, selected fault/binding, the scenario catalog, and its
`GeneratedChallengeBehaviorContract`; the selected scenario is runtime state on
the challenge controller until solver-gated faulted validation completes.
`GeneratedBoardInstance` owns that contract and the definition references the
same object identity. `GeneratedChallengeController` uses the shared contract
for faulted validation and functional completion, while
`GeneratedBoardVerifier` uses it for healthy validation. The generic
controller records the solver-gated healthy/faulted stages, applies the
selected binding, invokes the contract, selects the compatible scenario, and
only then transitions to READY. It validates that private fault infrastructure
is simulation-owned but not a logical component, external-power element, or
detachable connection. Value-mutating effects also expose their real
`ResistorElm` target so ownership validation rejects a fault that claims one
component while mutating another even when its private-element list is empty.

During either preparation stage, `CirSim` disables board power, the meter,
PCB probe placement, component selection, and component actions at their
actual event/mutation boundaries. READY restores normal interaction; healthy
fixtures and legacy circuits remain ungated. After READY, generic board checks
continue and the selected fault must remain applied. With powered, restored
target hardware the selected strategy rechecks the symptom; unpowered or
intentionally isolated hardware is allowed while fault binding integrity still
holds. Developer-only clear/reapply uses an explicit scoped exception.

Replaceable hardware distinguishes the stable logical board slot from the
physical part. `ReplaceableComponentSlot` owns the fixed R1 designator,
intended immutable board specification, pads/nets, and current occupancy;
`PhysicalResistorPart` owns a stable part-instance ID, immutable nameplate,
complete CircuitJS backing, two public terminals, optional internal fault binding,
and loose/installed location. A fault switch is inside the failed original's
public two-terminal path, so the removed physical part measures electrically open
instead of merely carrying fault metadata. `PhysicalPartInventory<PhysicalResistorPart>`
is a typed view over the runtime-owned inventory and retains the original
failed resistor alongside healthy replacement choices. Changing a
part never mutates a nameplate or closes the original fault switch.

`ResistorSlotController` is the only owner of R1 install/remove graph changes.
It requires genuine board power isolation, no meter overlay, and a ready
challenge. Each part keeps its fixed, unique hidden solver coordinates while the
two detachable R1 attachment wires are retargeted to the installed part's public
terminals. Removing the wires isolates the complete backing without removing it
from the active solver, so loose parts are individually probeable and cannot be
reconnected by a later install. The PCB layout, pads, traces, and R1 designator stay
stable while the renderer displays the installed physical part's bands.

Family-specific `GeneratedRepairValidator` implementations, reached through
the shared `GeneratedChallengeBehaviorContract`, decide functional completion
from solved behavior. The LED validator requires healthy installed
physical R1 and LED1 parts, powered board, no active meter overlay, 5-15 mA LED
current, matching resistor current, and illuminated operational state. A missing
or reversed LED therefore cannot complete an otherwise repaired R1 challenge.
Incorrect but electrically valid replacements simply remain READY. `COMPLETED` is latched
after a solver-backed successful repair; later board changes still affect the
electrical simulation honestly but do not retract the first verified repair.

The package-visible PCB tray-slice accessor is verifier-only integration access.
It exposes the same paginated loose-part slice used by rendering and hit testing,
so developer verification can compare physical marker geometry and page state
without embedding testing behavior in normal drawing.

`GeneratedBoardInstance` is family-agnostic. Mutable repair and catalog state is
held by its optional `GeneratedBoardFamilyState`; the LED family provides
`LedIndicatorFamilyState` for the R1 and LED1 slots, typed views over the shared
runtime inventories, non-depleting catalogs, and family-specific electrical
allocation. Generic runtime simulation-element ownership remains on the
instance. Future component families must add their own family state rather than
component-specific instance fields or getters.

`PhysicalLedPart` is intentionally distinct from `PhysicalDiodePart`. It owns a
stable acquired identity, immutable LED nameplate, one actual CircuitJS
`LEDElm`, distinct anode/cathode measurement endpoints, installed/loose state,
and installation orientation. LED catalog rows are specifications only and do
not own solver elements or become probe targets. Acquisition allocates a new
physical ID and collision-free hidden backing element without depleting the
catalog. `LedSlotController` retargets the existing LED1 attachment wires and
component/operational bindings to the installed part. Correct orientation maps
anode to `LED1.A` and cathode to `LED1.K`; reversed installation swaps the real
backing terminals. Forward diode readings, reverse blocking, illumination, and
repair completion remain consequences of the `LEDElm` and CircuitJS solver, not
renderer or meter overrides. Installed and loose LED drawings retain cathode
polarity cues, while loose parts use the existing paginated tray architecture.

The second generated family is `DIODE_PROTECTED_INDICATOR`, with the series
topology VIN -> D1 -> R1 -> LED1 -> GND. `DiodeProtectedIndicatorFamilyState`
owns the D1 slot, its typed view over the runtime inventory, non-depleting
catalog, and physical-part serial allocator. None of those diode concepts are
fields or getters on
`GeneratedBoardInstance`. The only family-state behavior used by generic
challenge orchestration is a target-agnostic predicate that reports whether the
faulted target remains installed.

`DiodeNameplate` is immutable catalog/physical specification metadata for the
generic silicon model. `PhysicalDiodePart` separately owns acquired identity,
its `DiodeElm`, public anode/cathode endpoints, location, installation orientation,
and optional internal fault binding. Repeated catalog acquisition allocates new
hidden backing coordinates and physical IDs; catalog rows never become probe
targets or deplete. The correct and reversed installation choices use the same
electrical diode specification, with orientation changing which public terminal
the fixed `D1.A` and `D1.K` board pads reach.

The original D1 carries a private series isolation switch inside its public
two-terminal path. Applying `D1 OPEN` therefore stops solved branch current and
keeps the LED dark both installed and removed, while diode mode measures the
physical original as OL in either direction. A healthy `DiodeElm` replacement
uses CircuitJS's built-in default silicon model and nonlinear solver. Its forward
drop, reverse blocking, branch current, LED operation, and challenge completion
all come from the solved graph; neither the workbench renderer nor the instrument
controller contains a D1 reading override.

The PCB renders D1 as a separate axial through-hole black body with metal leads,
a contrasting cathode band, a D1 reference, and a K marking aligned to the actual
installed polarity. Removed diodes retain probeable anode/cathode identity in the
parts tray. Diode leads use the same detachable-connection boundary as resistor
leads, so either D1 lead can be lifted, measured in isolation, and reconnected
without changing stable pad or net identity.

## Task 27 parallel dual-indicator family

`PARALLEL_DUAL_INDICATOR` is the first player-facing family with two real
parallel CircuitJS branches:

```text
VIN -> R1 -> LED1 -> GND
VIN -> R2 -> LED2 -> GND
```

Its stable logical board has four nets (`VIN`, `BRANCH1_NODE`,
`BRANCH2_NODE`, `GND`) and five components (`J1`, `R1`, `LED1`, `R2`,
`LED2`). `VIN` intentionally has pads `J1.1`, `R1.1`, and `R2.1`; `GND`
intentionally has `J1.2`, `LED1.K`, and `LED2.K`. Those stable pad/net IDs
remain the PCB identity. The verifier may inspect transient CircuitJS node
numbers after analysis to prove the three-pad networks are joined, but those
numbers are never stored as board identity.

Seeds 0, 2, and 3 select the validated 5 V / 330 Ohm + 680 Ohm, 9 V / 680
Ohm + 1.5 kOhm, and 12 V / 1 kOhm + 2.2 kOhm configurations. The generated
CircuitJS source, resistors, and LEDs supply all solved currents, voltages,
illumination, and meter readings. The initial `PARALLEL_R1_OPEN` fault is a
real series isolation switch in branch 1, so LED1 goes dark while the ideal
source leaves branch 2 operating.

`ParallelDualIndicatorGeneratedBoardValidator` checks healthy branch currents,
branch current equality through each resistor/LED pair, branch voltage sums,
shared VIN/GND voltage, and KCL using the CircuitJS source current normalized
to the source-delivery direction:

```text
I_source_delivery = I_R1 + I_R2
```

The dedicated parallel verifier records branch-2 current before opening R1 and
requires it to remain within solver-safe tolerance afterward. It also drives
the existing DC voltmeter across VIN, R2, and LED2. The separate
`ParallelResistanceMeasurementFixture` uses two real `ResistorElm` instances
in a 1 kOhm || 10 kOhm network, verifies approximately 909.09 Ohm in both
probe orientations, then isolates each path and verifies the remaining 1 kOhm
or 10 kOhm result through the active meter stimulus.

Generic resistor repair now depends on the small
`ReplaceableResistorFamilyState` contract rather than `LedIndicatorFamilyState`
or hard-coded R1 pad strings. Both LED and parallel families provide the slot,
inventory, catalog, and physical-part ID allocator. The slot supplies the
component ID and pad terminal order, so R1 removal/replacement retargets the
actual declared bindings. The parallel workbench exposes only the R1 resistor
workflow; R2 and both LEDs remain fixed but their PCB pads and probes remain
available.

The existing one-sided router now accepts the parallel family's two three-pad
nets. It emits root-to-each-pad same-net copper, prefers reusing a compact
same-net trunk, continues to enforce unrelated-net clearance and routing
courtyards, and validates every endpoint. The broad Task 26 three-consecutive-
failure abort was removed; attempts remain bounded and retain the last failure
for diagnostics. Task 28 replaces the oversized simple placement with generic
topology-aware grouping and derives the final outline from occupied PCB content.

## Task 33 wrong-repair semantics and post-repair validation

Post-repair behavior is represented by the generic `GeneratedRepairStatus`
contract boundary. Family repair validators classify a solved board as
`STILL_FAULTED_OR_NONFUNCTIONAL`, `DEGRADED_BUT_OPERATING`, or
`CORRECTLY_RESTORED` using live CircuitJS currents, component relationships,
and operational state. The status is developer/verifier-facing state and is
not rendered in the normal player UI. The existing boolean
`isFunctionallyRepaired` contract remains available and is true only for
`CORRECTLY_RESTORED`.

`GeneratedChallengeController` completes a challenge only after the behavior
contract reports `CORRECTLY_RESTORED`; it does not compare an installed
catalog value, part ID, or nameplate with a hidden expected resistor. This
preserves Task 30's alternate-repair principle while allowing the solver to
reject a physically installed resistor whose electrical result is outside the
family's healthy contract. Missing/open or dark behavior remains
`STILL_FAULTED_OR_NONFUNCTIONAL`, while nonzero operating behavior outside the
healthy current range is `DEGRADED_BUT_OPERATING`.

The deterministic LED seed-3 proof uses a 12 V board with a generated 1 kOhm
R1 requirement. Removing the original faulted part and installing the
physically compatible 2.2 kOhm catalog part creates a distinct physical
resistor instance whose actual `ResistorElm` is 2200 Ohm. CircuitJS then
solves nonzero LED/resistor current above the illumination threshold but below
the 5-15 mA healthy contract, so the board operates in a degraded state and
the ticket remains incomplete. Removing it and installing a distinct 1 kOhm
instance restores the healthy solved current and completes the same generic
contract. The original fault binding remains on the loose original part.

`ReplacementDeveloperVerifier.verifyWrongRepair` covers the electrical,
physical-identity, inventory, attachment, and still-faulted assertions. The
`-WrongRepairNormalPlayer` browser route covers the genuine CDP mouse/keyboard
flow and captures the wrong-installed powered state and the completed state.
These developer-only checks do not add diagnosis metadata or wrong-part
messages to normal UI.

Task 34 adds the first component-specific stress boundary without generalizing
ratings to other part families. `ResistorNameplate` carries an immutable hidden
rated wattage, and `ResistorCatalogEntry` carries the catalog specification
used when a distinct physical acquisition is created. `PhysicalResistorPart`
retains that rating, its stable identity, and a private
`ResistorSecondaryOpenPath`; the latter is a real CircuitJS `SwitchElm` in the
part's public second-terminal path and is intentionally independent of
`GeneratedFaultBinding`. `ResistorSlotController` continues to own physical
R1 replacement graph changes, while `ResistorStressDamageSystem` alone owns
resistor stress state and secondary-open transitions.

The stress system samples the live solved `ResistorElm.getPower()` value and
uses the ratio of actual power to the immutable rating for deterministic
service-time accumulation. A powered-off board, loose part, active temporary
meter stimulus, or DC meter loading cannot advance persistent damage. At the
failure threshold the owned path opens, causing CircuitJS current and board
behavior to change naturally; the same failed part remains open after removal
and reinstallation. Explicit board reset clears secondary stress state and
closes only the secondary path, preserving the generated fault. Developer
verification is available only through the stress route and reports electrical
proof; the normal player UI never displays rating, stress, damage, thermal, or
failure diagnostics.

Task 34's player-facing manual gate was completed through Computer Use on the
active Windows desktop in Edge. The primary architect used normal visible
mouse/keyboard interaction on seed 3 to select and remove original R1, acquire
and install the 220 Ohm replacement, power the board, observe initial LED
operation with the original complaint and no stress diagnostic, advance only
the permitted developer service-time seam, and observe the same installed part
after secondary open with the LED dark and no diagnostic UI. The primary
Computer Use screenshots are `computer-use-severe-overload-powered.png` and
`computer-use-secondary-failure.png` under `docs/task-evidence/task-34/`.

Headless/CDP routes remain supporting evidence only. Their distinct supporting
screenshots are `initial-board.png`, `severe-overload-powered.png`,
`secondary-failure.png`, and `correct-restored.png`. Failed-part identity,
graph ownership, and solver measurements are supported by the developer/CDP
verifier rather than treated as substitutes for the direct player-facing gate.

---

## Task 34(A) — Core extensibility boundaries

Task 34(A) hardens the seams needed to add future physical part families and
instrument modes without making the common workbench a catalog of component
types.

PhysicalBoardRuntime is the owner of runtime identity and association. It
registers PhysicalBoardSlot instances, physical part instances, inventory
ownership, runtime capabilities, and mutation providers. A slot owns its
board package, pad IDs, terminal IDs, net IDs, and installed-part association.
PhysicalPart exposes reusable identity, specification, package, terminal,
electrical-backing, mount-state, provenance, failure-state, render metadata,
and capability contracts. PhysicalPartIdentityFactory allocates IDs through
the runtime-owned inventory namespace; family generators retain only the
electrical topology and family-specific validation they actually own.

WorkbenchCapabilityRegistry and WorkbenchCapabilityStrategy provide the
operation seam. PhysicalSlotMutationProvider implementations own remove, lift,
reconnect, restore, replacement, catalog, and loose-part behavior for their
declared slot/capability. PcbWorkbenchController discovers those providers
through the runtime and renders generic controls; it does not dispatch on
resistor, diode, LED, or reference-designator names.

PhysicalPartRenderRegistry composes PhysicalPartRenderProvider and
PhysicalPartRenderProbeProvider implementations. Typed PhysicalPackage and
PhysicalPartRenderMetadata carry package geometry, terminal geometry, visual
markings, polarity/orientation, hit regions, selection bounds, pads, and
probe targets. PcbWorkbenchRenderer performs common traversal, transforms,
selection, and probe orchestration. Providers draw both fixed and replaceable
parts, including loose/tray instances; the renderer does not decide
electrical behavior.

InstrumentModeProvider and InstrumentModeStrategy are the production mode
contract. InstrumentModeRegistry composes the built-in providers through a
bootstrap seam and accepts later production registrations with duplicate,
developer-only, and invalid-provider rejection. InstrumentController owns
common pointer/probe/UI lifecycle only. A registered visible provider can
create a button after controller construction, receive activation and probe
events, update its display, and clean up when switched or exited. DC voltage,
resistance, continuity, and diode test continue to use the CircuitMeasurement
boundary and CircuitJS-backed measurements.

The architecture verifier includes positive and negative canaries for
3–6-terminal parts, package connectivity, provider-owned rendering and probe
resolution, capability discovery, and post-construction visible instrument
registration. Normal UI continues to omit original numeric resistor values,
ratings, stress/damage state, injected fault identity, and other developer
diagnostics.

The final architect-owned visible gate used the built application at
tsjChallenge=led&seed=3 and tsjChallenge=diode&seed=3. Direct visible clicks
selected LED1, D1, and R1; power-off controls exposed lift/reconnect/remove;
lift/reconnect restored physical identity and powered operation; current
browser diagnostics contained no error or warning entries. Headless
verifiers and the visible gate are recorded in the Task 34(A) completion
report.

---

## Task 35 — Generalized physical specifications and catalogs

Task 35 completes the reusable physical-part/specification boundary needed by
the next component family without moving family electrical behavior into the
generic runtime.

`PhysicalSpecification` is immutable technical catalog data. It exposes a
stable specification ID and an extensible `Vector<PhysicalRating>` seam;
resistors currently contribute `PowerRating`, while diode, LED, and basic
specifications contribute no ratings. This keeps the generic runtime unaware
of future rating kinds such as voltage or capacitance voltage. The
`PhysicalPartCatalog<E>` contract is typed on reusable `PhysicalCatalogEntry`
rows, and `AbstractPhysicalCatalogEntry` owns common immutable entry identity,
specification, orientation metadata, and player-visible metadata. A future
family can add its own specification fields and electrical factory without
copying inventory or identity code.

`PhysicalNameplate` remains the player-visible privacy boundary. A catalog row
may contain hidden model/value/rating data in its `PhysicalSpecification`, but
the workbench renders only the physical instance's nameplate. Generated fault
ownership, stress/damage state, private original values, and hidden ratings are
not inferred or displayed from the generalized specification contract.

Production catalog acquisition preserves this boundary: the resistor, diode,
and LED slot controllers retain the exact immutable specification object from
the selected `PhysicalCatalogEntry`, while `PhysicalNameplate.forPhysicalPartId`
copies only the entry's permitted visible fields onto the newly allocated
physical identity. Slot/component IDs therefore remain separate from catalog
specification IDs, repeated acquisitions share immutable specification identity
but receive distinct physical IDs, and removal/reinstallation does not rebuild
either identity. Generated original parts continue to use their own privacy-safe
nameplates, so hidden original values, ratings, fault state, and stress state
remain unavailable to normal-player UI.

`PhysicalPartInventory<P>` is the only runtime-backed identity/inventory
mechanism. Resistor, diode, and LED generators now use typed views over that
inventory; their old family inventory wrappers were removed. Acquisition still
allocates a new stable physical ID, while removing and reinstalling the same
part preserves its identity and replacing it acquires a new one. Slot
controllers and capability providers remain family-owned where they create
CircuitJS elements, retarget electrical bindings, interpret polarity, or
validate family behavior.

`PhysicalPartOrientation` carries `NON_POLARIZED`, `NORMAL`, and `REVERSED`
metadata. Generic part and render contracts carry the orientation, while
diode/LED providers interpret reversal for electrical terminals and visual
polarity. Terminal names and pad IDs remain stable independently of render
orientation. Resistor power stress and secondary-open behavior remain owned by
the resistor implementation and are unchanged.

Package identity is declared by stable package ID. `PhysicalPackage`
canonicalizes endpoint order and sorts its normalized internal-connection set;
slot compatibility, PCB footprint lookup, and physical render lookup all use
the same package definition equivalence rule. A same-ID conflicting definition
is rejected deterministically. The developer-only Task 35 canary proves
reordered equivalent definitions through slot installation, footprint lookup,
installed rendering, loose rendering, removal, and reinstall identity, and
proves conflict rejection without adding a player-visible component family.

The selected catalog entry now controls workbench availability and the install
button label, so future entries with different compatibility do not inherit
the first entry's state. The Task 35 canary also proves a non-capacitor
three-terminal future part's specification/nameplate separation, stable part
identity, runtime inventory lifecycle, terminal/pad identity, CircuitJS
backing, capability discovery, footprint provider, and render provider.
No capacitor implementation or Task 36 behavior belongs to this boundary.

## Quick Play selection and developer regression seam

The normal `tsjQuickPlay=true` entry uses the U04 session coordinator and
`QuickPlaySelector`. The selector obtains family entropy and seed entropy, then
maps the latter through the chosen family's explicit envelope. It does not alter
topology, component values, faults, layout or measurements itself. The current
sets are LED `{0,2,3,4}`, diode/parallel/RC `{0,2,3}`, NPN/NMOS `{0,1,2}`, relay
`{0,1,2,3,4,5}`, and RB15's eleven qualified seeds listed above. The composed
controller is offered separately in the U04 family menu on `{0,3}`.

`QuickPlaySession.forCandidate` checks actual selected/generated identity before
publication. U04 retains the exact published board and current replay across
menu/ticket/workbench transitions; a new session owns fresh graph, inventory and
challenge state. Explicit normal replay/challenge entries precede random Quick
Play. Developer fixtures require the separate debug route and cannot replace a
normal replay. Normal UI shows public replay/build information, complaint,
markings and catalog choices, with no selected fault or private original IDs.

The original debug-only Quick Play verifier and Finish Job control remain a
separate regression seam over the existing challenge completion owner. They test
selection envelopes, exact seeds, fresh sessions, rejected unrepaired completion,
valid physical repair and privacy. Normal U04 uses the explicit customer retest
and results screens described above. The maintained native canaries exercise
arbitrary entropy, including full signed-long extremes and both known unroutable
arbitrary RB15 seeds, without allowing those values into normal random selection.

## Task 36 — capacitor foundation, RC delay, and stored-energy readiness

Capacitors now have an immutable typed `CapacitorSpecification`, separate
player-facing `CapacitorNameplate`, reusable `VoltageRating`, catalog entry,
and distinct runtime `PhysicalCapacitorPart` identity. A catalog selection
retains the exact immutable specification while each acquisition receives a
new physical part identity. The original C1 remains the sole fault-owning
physical part, so removing and reinstalling it restores its generated fault;
a catalog replacement never inherits that fault. Neither a catalog ID nor a
specification ID is used to decide repair success.

The physical package/provider boundary now includes radial electrolytic and
ceramic through-hole capacitors. The electrolytic package owns `+`/`-`
terminals, polarity stripe/plus rendering, and permitted value/rating marking;
the ceramic provider owns its compact `104` marking. Footprint, installed and
loose-part render geometry, and probe targeting remain package/render-provider
owned rather than component-family switches in the generic workbench or PCB
renderer. Reversed electrolytic installation is rejected by terminal/package
compatibility; this task does not model reverse-install damage.

`RC_DELAY` / `RC_CHARGE_DELAY` is the first deterministic temporal family. It
uses ordinary CircuitJS `CapacitorElm` elements: `VIN -> R1 -> RC_OUT`/J2,
with C1 and R2 each from `RC_OUT` to `GND`, and the healthy ceramic C2 directly
from `VIN` to `GND`. Stable pads and nets include `VIN`, `RC_OUT`, and `GND`.
Its current documented seed envelope is: seed 0 = 5 V / R1 12 kOhm / R2 10
kOhm / C1 positive-lead open; seed 2 = 9 V / R1 15 kOhm / R2 10 kOhm / C1
short; seed 3 = 12 V / R1 15 kOhm / R2 10 kOhm / C1 positive-lead open. C1
is 33 uF / 16 V, C2 is 100 nF / 50 V. The actual R2/C1 power-off discharge
constant is `.330 s`; effective healthy charge constants are about `.180 s`
for seed 0 and `.198 s` for seeds 2/3. The profile performs a genuine
external isolation for `1.000 s` and uses `.100 s` and `.800 s` power-on
checkpoints. R1 limits the short-fault source current.

`GeneratedTemporalBehavior` is an optional family-owned contract. The generic
challenge lifecycle invokes it without knowing an RC component or fault ID.
The RC implementation performs a genuine external power-off isolation and
resistive discharge through the real graph, advances bounded CircuitJS solver
time, retains a pre-fault healthy sample, then samples the faulted output and
classifies healthy delayed rise, open-too-fast, or short-stuck-low from those
live solver samples. Generic `Finish Job`
therefore accepts only a functionally valid timing repair, not a matching
part/catalog identity; instantaneous families retain their existing behavior.
`GeneratedLiveTemporalSimulation` is a second optional generic seam: a family
may request a small bounded solver-time increment during an ordinary live UI
update. `CirSim` performs only that real solver advance and never receives an
RC ID, a waveform, or a display formula. RC requests `.005 s` per live update
so the visible C1/R2 charge and discharge complete at a usable cadence while
remaining ordinary `CapacitorElm` physics. Once a challenge is completed, the
generic controller no longer replays its temporal profile on later frames or
on a repeated direct Finish Job request: only the exact `READY` state may run
the functional repair profile. `COMPLETED` records the successful customer
retest. Returning to the retained board permits power, instruments, PCB
selection, part acquisition, and physical changes under their ordinary safety
guards. Later changes affect the live electrical simulation but do not retract
or rerun the recorded retest. The player's actual live capacitor state is retained.

`BoardPowerState.UNPOWERED` remains external source isolation. Optional
`ActiveMeasurementReadinessCapability` adds a separate, generic stored-energy
policy with one documented residual-voltage threshold of `.25 V`. The RC
policy reports `POWER OFF`, `SETTLING`, or `DISCHARGE` before it returns ready and
maps every exposed board pad back to the installed storage part's physical board
nets; loose physical parts remain relevant only when their own terminals are
selected. Both the measurement adapter and CirSim's direct resistance/diode
transactions enforce it, preventing temporary overlays until the real circuit
has discharged. DC voltage receives a provider-gated live reading only for
this temporal board; ordinary boards preserve the legacy one-shot path.
An active OHM/continuity/diode transaction is itself a real source and can
recharge C1; after cleanup the same generic policy correctly requires another
natural R2 discharge before the next active transaction.

Quick Play now has six eligible normal-player families, including `RC_DELAY`,
`NPN_LOW_SIDE_SWITCH`, and `NMOS_LOW_SIDE_SWITCH`. Its generic completion path
uses the temporal repair contract when present, while explicit
fixture/challenge precedence and normal-player fault/privacy boundaries remain
unchanged.

## Task 37 — NPN low-side switch family and tray correction

The NPN family keeps CircuitJS as the electrical source of truth. Its bounded
topology has independent `LOAD_VIN_INPUT` and `CONTROL_VIN_INPUT` sources,
`RLOAD -> LED1 -> Q1.C` on the load path, `RB -> Q1.B` with `RPD` to ground,
and `Q1.E` on the ground net. Stable logical nets are `LOAD_SUPPLY`,
`CONTROL_INPUT`, `BASE`, `LOAD_NODE`, `COLLECTOR`, and `GND`; stable Q1 pads
are `Q1.B`, `Q1.C`, and `Q1.E`. `NTransistorElm`/`TransistorElm` post order
is explicitly preserved as base/post 0, collector/post 1, emitter/post 2,
and the family validators measure live transistor, LED, resistor, and node
values for healthy, faulted, and repaired behavior.

The physical foundation adds an immutable `NpnSpecification`, a TO-92 package
with ordered B/C/E terminals, `PhysicalNpnPart`, and a replaceable Q1 slot.
`StandardPcbFootprintProviders` owns the registered TO-92 footprint and
`StandardPhysicalPartRenderProviders` plus
`PhysicalPartRenderProbeProviders` own installed/loose body and probe geometry.
Catalog acquisition allocates a separate live `NTransistorElm` backing and
physical identity. The original Q1 retains its private generated fault when
removed and reinstalled; a catalog replacement is a distinct fault-free part.
`NpnSlotController` retargets the existing detachable graph connections so
loose measurement and replacement remain solver-backed.

The family fault boundary includes collector/emitter open, collector/emitter
short, base-resistor open, and load-path open effects. Fault infrastructure is
owned by the original physical part and is not copied into replacements.
`NpnLowSideSwitchFaultValidator` and
`NpnLowSideSwitchRepairValidator` consume solver state and the generic
challenge lifecycle; repair success requires the live circuit to switch both
on and off and does not recognize a component ID, catalog ID, or hidden fault
flag. `NPN_LOW_SIDE_SWITCH` is registered in Quick Play without exposing
fault, answer, or physical metadata in the normal player UI.

The two connector positive pads have independent authoritative
`PowerInputNameplate` records. The NPN layout receives those records from the
generated physical board specification, and the renderer resolves a targeted
positive pad to that pad's own display label (`+5V`, `+9V`, or `+12V`); return
pads resolve to `GND`. This prevents a multi-input board from collapsing every
positive connector label to an aggregate `VIN` label while preserving the
generic single-input fallback for older families.

The NPN ground copper is routed as a shared trunk from J1.2 to J2.2, RPD.2,
and Q1.E. The route validator now rejects duplicate points, repeated or
overlapping segments, non-adjacent self-intersections, and backtracking while
allowing adjacent continuous/orthogonal segments and intentional same-net
topology. The NPN generator consequently has no old long ground detour or
ambiguous crossing in its stable route IDs.

Instantaneous NPN repair and compatibility checks are observational: they may
temporarily command the real solver-backed board to test a state, but capture
the prior commanded state and restore it in `finally`. The RC temporal family
remains intentionally stateful because its validation advances real solver
time and models stored energy. A developer-only
`data-tsj-npn-electrical-report` exposes the live full-precision healthy
envelope only when the NPN verifier flag is active; normal player pages never
receive the attribute or its hidden terms.

`NpnLowSideSwitchRepairValidator.getRepairStatus()` captures the command state
before its precondition gates, performs the genuine healthy ON/OFF CircuitJS
profile, and restores the command through `NpnLowSideSwitchFamilyState` on
every exit path, including early nonfunctional returns. The developer proof
also snapshots the live control voltage, load/base/collector currents, and
collector voltage around faulted/wrong and correctly repaired status queries
for both C-E-open commanded-ON and C-E-short commanded-OFF cases. The
snapshot is intentionally solver-backed; it is not a second bookkeeping model.

The instantaneous NPN fault, scenario, and repair validators share a narrow
`CirSim` observational-validation depth. While that depth is nonzero,
`needAnalyze()` still analyzes and solves the real switched graph but does not
clear the active instrument through an intermediate topology refresh. Each
validator owns a nested `try/finally` restoration, so candidate evaluation and
automatic ready-state checks cannot leak a temporary command into the next
candidate or into the player view. `GeneratedScenarioCatalog` orders compatible
scenarios by stable scenario ID, and the selected scenario then applies its
explicit family presentation boundary: NPN not-switching is presented
commanded ON/high, while NPN stuck-active is presented commanded OFF/low.
Temporary active-measurement cleanup removes its overlay and solver elements
without manufacturing a new generated-board verification request when no real
board mutation is pending; legitimate board, power, and probe changes retain
their normal refresh/verification behavior.

The parts-tray correction is generic rather than family-specific. Fixed RC,
seeded LED/diode/parallel, and NPN layouts all call the same tray placement and
geometry validation seam. The compact-board calculation excludes tray chrome,
then the shared invariant moves the tray to a valid canvas side and rejects
any overlap with the board outline. `PcbLayoutDeveloperVerifier` additionally
regenerates the Q1 footprint through the registered TO-92 provider and checks
placement, body, courtyard, pad coordinates, escape vectors/lengths, and B/C/E
ordering. This preserves provider ownership while keeping the tray visible,
selectable, paginated, and probeable.

Focused Task 37 correction validation covers the JDK 8/GWT production build,
the four-seed natural NPN envelope, the 16-case forced seed/fault matrix for
seeds 0, 1, 2, and 3, and four ordinary Quick Play NPN routes,
provider/renderer and architecture boundaries, layout determinism/tray
separation, Quick Play, RC/stored-energy, and LED/diode/parallel regressions.
Visible in-app Browser evidence is stored under
`docs/task-evidence/task-37-correction/`. The renderer still shows the compact
physical `NPN` body and B/C/E markings; improving that silkscreen fidelity is
future work, not an electrical-truth blocker for this milestone.

The final correction's focused verifier regenerates ordinary Quick Play NPN
seeds 0, 1, 2, and 3, compares each raw J1.1/J2.1 `PcbSilkscreenLabel` and
rendered targeted label to the generated physical nameplates, and preserves
the family-specific normal-player envelopes: legacy families use 0, 2, and 3;
NPN uses 0, 1, 2, and 3. The seed-1 ordinary route presents the solver-backed
stuck-active complaint, restores Q1 through the real workbench path, and
finishes through the generic completion boundary without exposing developer
metadata.

## Task 38 — NMOS low-side switch family

The NMOS family keeps CircuitJS as the electrical source of truth. Its bounded
topology uses independent load and control supplies: `LOAD_SUPPLY -> RLOAD ->
LED1 -> Q1.D`, `Q1.S -> GND`, and external control infrastructure -> `J2.1` ->
the real board gate net -> `Q1.G`, with `RPD` from that same gate net to ground.
The command switch is outside the physical-board boundary, so `J2.1` is the
board-side commanded voltage. Stable logical nets are `LOAD_SUPPLY`,
`CONTROL_INPUT`, `LOAD_NODE`, `DRAIN`, and `GND`; `J2.1`, `RPD.1`, and `Q1.G`
share `CONTROL_INPUT`, and stable physical pads remain `Q1.G`, `Q1.D`, and
`Q1.S`. No TP1/TP2 pseudo-headers are generated.

At the CircuitJS binding boundary, `NMosfetElm`/`MosfetElm` post order is
permanently documented as post 0 = gate, post 1 = source, and post 2 = drain.
The generated model remains a three-post NMOS with its default body diode
enabled and no exposed body terminal. Physical package order is deliberately
G/D/S and is translated explicitly to solver posts G/S/D. The solver's legacy
MOSFET channel coefficient is configured through the typed NMOS specification;
it is not treated as BJT beta or as a base-current model. Healthy validation
measures live VGS, VDS, load/LED current, control/load supply voltage, and
`getCurrentIntoNode(0)` gate current, which remains effectively zero.

The fault boundary contains Q1-owned D-S open, D-S short, and gate-path-open
effects. D-S short uses a 0.1-ohm solver shunt plus a series private board-path
switch. That switch remains in the original part's electrical backing when the
part is loose or reinstalled, and is opened when a distinct catalog backing is
installed; replacements do not inherit the original `GeneratedFaultBinding`.
Fault and scenario compatibility checks command the real control switch only
inside an observational boundary and restore the prior command in `finally`.
Generic repair status requires healthy live ON and OFF behavior and does not
recognize a component ID, catalog ID, or hidden fault flag.

The physical layer adds typed NMOS specification, TO-92-style G/D/S package,
installed/loose renderer and probe target, private original-fault identity,
replaceable Q1 slot, and a catalog that allocates a distinct live
`NMosfetElm`. The one-sided PCB layout uses the registered provider for Q1
footprint geometry, pads, keepout, and routing parity; visible
`CONTROL_INPUT` copper branches from J2.1 to RPD.1 and Q1.G on the compact
one-sided board. `NMOS_LOW_SIDE_SWITCH`
is appended to Quick Play at index 5 with the validated normal-player seed
envelope `{0, 1, 2}` mapping naturally to D-S open, D-S short, and gate open.
Complaints remain symptom-only: controlled load does not turn on, or remains on
when control is low.

Task 38 validation includes the dedicated NMOS developer verifier, deterministic
fault/seed canary, provider/layout parity, NPN/Quick Play regression, JDK 8/GWT
OBF build, and visible in-app Browser evidence under
`docs/task-evidence/task-38/`. The standalone Edge PowerShell harness remains
unavailable in this environment because its WMI/CIM process query returns
`Access denied`; this is recorded as a harness limitation rather than a
product pass. The permanent control-boundary canary proves ON/OFF voltage
agreement at J2.1/RPD.1/Q1.G, board-power isolation, absence of TP1/TP2, and
J2-rooted visible copper. The corrected layout also avoids unrelated trace
crossings for seeds 0 through 3 while preserving provider parity, clearance,
keepouts, deterministic routing, and parts-tray separation. Fresh visible
Browser evidence covers the symptom-only complaint, 5 V gate/source, the
D-S-short low-control case with both J2.1 and Q1.G at 0 V while the load stays
active, power-off Q1 removal, catalog replacement, and repair verification.

## Powered dual-unit chips and the level warning board (E09)

`PoweredDualChipElm` is one solver element for one physical package: eight pins,
or fourteen for the E10 counter.
Both units share the package's real VCC and GND pins, so losing supply or removing
the part affects both. It models only what the boards need: an output that is a
finite resistance to the chip's GND pin (open-collector comparator) or to its GND
or VCC pin (push-pull gate) and otherwise open, a finite supply current drawn
between VCC and GND, and no output action outside the stated supply range. A unit's state follows the previous accepted
solver step; it has no propagation delay, input bias current, offset or slew
model. `PoweredChipSpecification` is the typed catalog identity, and
`PhysicalServicePart` owns replacement: one internal unit is never replaced
alone, and only the generated original owns the fault inside it.

`LEVEL_MONITOR` (player name "Level warning board") uses an LM393 in DIP-8. An
off-board sensor on J2, modelled as a resistance to ground with R1 pulling up,
is compared with thresholds at one third and two thirds of the 9 V or 12 V
supply. LED1 lights below the low threshold and LED2 above the high one through
the shared R5. Sensor levels are LOW, NORMAL and HIGH; the customer retest and
the complaints read only the two lamps across those three levels. Admitted
faults are R1, R2, R4 or R5 open, LED1 open, and either comparator output dead.
The generator declares three placement groups (connectors, comparator with its
divider, lamps). Without them the two-row chip on one copper face routed only
after dozens of rejected placements, about five seconds a board.

A level board still needs several routing attempts, so its construction job
routes one attempt per step (`ProceduralPcbLayout.begin`) and then assembles
with that sealed layout. A diagnostic proof likewise copies its owner's sealed
layout for each hypothesis instead of routing again; the copy is taken only when
the routing seeds, parts, pads and nets match, and only inside that call.

`DOOR_INTERLOCK` ("Guard interlock board") uses a 74HC2G00 dual NAND on a DIP-8
adapter (`LOGIC_DIP_8`, the same geometry with the gate chip's pin names). Off-board
door and guard switches on J2 and J3 pull two inputs up against R1 and R2. The
first gate lights NOT READY; the second inverts it and lights READY, at 3.3 V or
5 V. The player sets each switch separately. Admitted faults are R3 or R4 open,
either LED open, and either gate output dead. An open pull-down is not admitted:
this model reads a floating input as low, so it would have no symptom. It shares
the level board's chip element, part identity and stepped routing.

A connector harness endpoint for an off-board part must be a post of that part or
of a lead the copper rebuild does not otherwise need. Binding it to the far end of
a board wire makes the rebuild treat that wire as part of the cable and leave a
second path beside the copper, which CircuitJS stops as a wire loop.

## Sequential logic and the push-button light board (E10)

The same chip element also models a 74LVC1G74 D flip-flop on a DIP-8 adapter
(`FLIPFLOP_DIP_8`): clock, D, not-Q, ground, Q, not-reset, not-set, supply. It
stores one bit. A low reset or set pin overrides the clock; otherwise a rising
clock stores D, but only when the chip was already powered on the previous step,
so a button held during power-up is not an edge. Losing supply clears the bit,
so it powers up with Q low. There is no propagation delay, setup or hold time,
metastability or clock bounce, and a floating input reads low.

`PUSH_TOGGLE` (player name "Push-button light board") ties not-Q back to D. The
J2 button clocks the chip against pull-down R1, so each press switches between
ON (Q, R3, LED1) and STANDBY (not-Q, R4, LED2). R2 and C1 hold reset low while
power rises and the J3 button pulls it low. Both buttons are momentary off-board
contacts, so the board has no held input state. The player presses each one; the
customer retest and the complaints read the two lamps after reset and three
presses, then restore the fitted chip's stored bit. Admitted faults are R2, R3
or R4 open, C1 shorted, either LED open and either output dead. An open C1 or R1
is not admitted because this model shows no symptom for it. Session restore and
a power cycle both return the light to STANDBY.

It is registered as MEDIUM. Its diagnosis waits for C1 to drain before each
resistance check across the board, and reads C1 last because the meter's own
current charges it with no path out when R2 is open. The recipe reads only the
points that separate the eight faults: a full two-state voltage sweep of them
did not fit the 640-step generation budget.

`PUSH_COUNTER` ("Button counter board") uses the same element as a 74HC393 dual
4-bit ripple counter in DIP-14 (`COUNTER_DIP_14`). Each half counts falling clock
edges and a high reset clears it; a clock already low at power-up is not an edge
and both halves start at zero. The J2 button raises the clock against R1, so a
release counts once. C1 holds reset high while power rises, R2 pulls it low and
the J3 button raises it. Lamps on the two lowest bits of the first half show zero
to three. The second half's clock and reset are tied to ground, and every unused
output has its own unconnected pad that is still driven and can be probed. An
observation saves and restores the first half's count. Admitted faults are R2, R3
or R4 open, C1 shorted, either LED open and either of the two used outputs dead.

Two 74LVC1G74 chips as a ripple counter were tried first and do not route on one
copper face (about half of sampled seeds failed), which is why the board carries
one counter chip.

## E11 seven-segment display

`SevenSegmentElm` (dump type 425) is eight diodes with the discrete LED's model on one
common node, cathodes or anodes together, plus the package's two common pins joined to
that node. Segment current is whatever the solved graph puts through each diode; a
segment or the common bond can be open. It has no overcurrent damage, series
resistance or reverse breakdown. `SevenSegmentSpecification` has a common-cathode and
a common-anode value sharing package `SEVEN_SEGMENT_10` (pins E, D, COM1, C, DP
along the bottom; B, A, COM2, F, G back along the top). A display slot accepts either,
and the shop offers both, so a wrong-polarity replacement fits and stays dark. The
renderer paints each bar from that segment's solved current through
`GeneratedComponentOperationalStates.glowLevel`, only while the part is mounted.

`SEGMENT_DISPLAY` ("Digit display board", EASY) drives segments b and c through R2 and
R3, and a through R1 behind the J2 switch, so the digit reads 1 or 7. The seed picks
the supply (3.3 or 5 V, with 150 or 330 ohm resistors) and the polarity, which
reverses the whole drive circuit, so routing takes the seed. Faults are R1 to R3 open,
segment a, b or c open and the common open. Each shows one of four complaints.

## E12 driver array

`DarlingtonArrayElm` (dump type 426) is a seven-channel sink driver of the ULN2003
kind in one DIP-16 package (`DRIVER_DIP_16`). Each input loads its driver with 10.5
kohm to the emitter pin and switches its channel on above 2 V and off below 1 V on
the previous accepted step. A channel that is on is 70 ohms from its output to the
emitter pin, so it only sinks, needs that return and drops voltage under load. Each
output has a solved clamp diode to COM. A dead channel is one output that no longer
conducts; the whole array is replaced.

`LAMP_DRIVER` ("Lamp driver board", EASY) feeds channels one and two from two
off-board switches through R3 and R4 and sinks two lamps supplied through R1 and R2.
The other five inputs are tied to ground and their outputs are unconnected: leaving
all ten pads unconnected made twenty nets, past the supported envelope's sixteen.
Faults are R1 to R4 open, either lamp open and either channel dead.

### Small chips and their boards

The E12 chips share `ServiceChipElm` (posts, a bit per internal failure, dumped) and
`ServiceChipSpecification`, which sells and fits them. Parts of one group share a
package: the slot accepts any of them and the shop offers each. A new chip of this
kind is registered once in the specification and once in the package, render and
envelope tables.

- `DarlingtonArrayElm` (426), group DRIVER.
- `VoltageSupervisorElm` (427), MCP120 kind: pulls its open-drain output low under
  4.50 or 2.90 V, both offered; released below 1 V. No reset delay.
- `ShuntReferenceElm` (428), TL431 kind used as a comparator: conducts while REF is
  more than 2.495 V above its anode, with a diode-like drop of about 2 V.
- `AnalogSpdtElm` (429), 74LVC1G3157 kind: A to B1 or B2 through 10 ohm, 1.65 to 5.5 V.

`SUPPLY_WARNING`, `BATTERY_CHECK` and `SIGNAL_SELECTOR` are assembled by
`ServiceBoardKit`, share `SweptBoardValidator`, `SweptFaultValidator`,
`SweptRepairValidator`, `SweptScenarioCompatibility` and
`ServiceBoardDiagnosticProvider`, and use `TwoStateLampFamilyState`: one test control
with two positions and a judgement over the lamps. The first two turn the board's own
supply down to three quarters. A ticket opens in the position where its complaint is
visible.

## E14 motor reversing

`MotorBridgeElm` (dump type 430), L9110 kind, is a service chip with four output
switches, each of which can fail open. `MOTOR_DRIVER` drives an off-board 100 ohm
winding with it. `MOTOR_REVERSING` uses two SPDT relays instead, each connecting one
side of the winding to the supply while the other stays on ground through its normally
closed contact, with fixed flyback diodes. `MotorDriveFamilyState` offers stop,
forward and reverse and reads the winding's solved current. `MotorRelayReadiness`
holds the meter and part service until coil current has died, and the diagnosis recipe
waits for each coil before reading it. The supported envelope now allows two relays on
a board. Neither board has direction lamps: across the motor they made the driver board
route twenty times slower and the relay board not route on one copper face.

## Task 39 — semantic player operations and customer retest

Generated boards expose one family-neutral `GeneratedBoardOperationCatalog`
through `GeneratedBoardInstance`. Operation IDs are stable semantic constants
(`CONTROL_INPUT_HIGH`, `CONTROL_INPUT_LOW`, and `CUSTOMER_RETEST`); the ID
validation rejects solver-node, pad, coordinate, collection-index, and UUID
identity. Family state owns the catalog and its
`GeneratedCustomerRetestProfile`, so the profile describes the required power
or input transition, observable output, timing/repetition, and unaffected
functions without exposing fault metadata or private values.

The NPN and NMOS HIGH/LOW operations dispatch the existing external
`SwitchElm` command switch and settle CircuitJS. Their customer profiles invoke
those same semantic operations and validate J2.1/gate and load response from
the solved circuit, restoring the prior command, board power, and physical
state in nested `finally` cleanup. Scenario compatibility, fault validation,
repair validation, and developer checks use the same boundary; there is no
validator-only control hook. LED, diode-protected, and parallel-indicator
families use the shared observation profile. RC owns a temporal profile that
delegates to `RcDelayTemporalBehavior` for a real board-power cycle and natural
stored-energy discharge rather than duplicating RC physics.

`GeneratedChallengeController` keeps live repair status, customer-retest
result, Finish Job, and latched `COMPLETED` state separate. A normal player
sees family-safe operation/retest controls in the service ticket. Retest is
required before completion. After completion, returning to the board keeps
semantic operations, power, instruments, PCB selection, and physical mutation
available under the ordinary isolation and readiness guards. The passed job
remains recorded; its retest control stays terminal and completion is not
silently rechecked. Board power still uses `BoardPowerController` and remains
independent from CircuitJS RUN/STOP.

## Task 40 — physical fault locus and serviceability admission

Task 40 adds a hidden physical-ownership boundary between a solver effect and
the workbench actions that can legally expose, isolate, repair, and retest it.
`GeneratedFaultLocus` classifies the owner as component-internal,
terminal/lead attachment, connector contact, or trace segment. Locus identity
is semantic and stable (`componentId`, terminal ID, or path ID); it never uses
a private solver switch, CircuitJS coordinate, post/index, collection index,
or generated UUID as a physical owner. `GeneratedFaultServiceability` carries
the legal observation, isolation, repair, and Task 39 customer-retest IDs.

`GeneratedFaultServiceabilityAdmission` is the candidate boundary. Admission
requires compatibility, a stable locus, non-empty service actions, the known
observation/workbench action whitelist, and `CUSTOMER_RETEST`. Runtime
validation then checks the installed original physical owner, terminal and
connection bindings, replacement provider, probe exposure, operation catalog,
and family controller providers. `Task40DeveloperVerifier` executes the
resulting remove/lift/reconnect/catalog-install operations through the real
`PcbWorkbenchController`, powers the board, and invokes the existing customer
retest; it does not accept metadata-only repair claims. A bogus repair ID is
rejected at candidate admission and cannot inflate owner metrics.

`GeneratedBoardInstance` retains the complete admitted candidate vector so
physical-owner metrics count every candidate owner rather than only the
selected binding. The selected owner remains separately available for runtime
integrity checks. Current examples include RC `C1` positive-lead attachment,
NMOS `Q1` public `G`/`D`/`S` terminals, NPN `Q1`/`RB` ownership, and component
internal ownership for the supported simple parts. Connector and trace owners
remain incompatible in normal admission; NPN `LOAD_PATH_OPEN` is retained
only as a forced developer fixture until a real path owner and repair primitive
exist. Normal UI surfaces none of this hidden fault metadata.

The current normal family corpus is 14 hypotheses: LED 3 (including the later
LED-owned open hypothesis), diode 1, parallel 2, RC 2, NPN 3, and NMOS 3.
Normal `DIODE_SHORT` is developer-only and NPN `LOAD_PATH_OPEN` was removed
from normal admission under the option-B resolution. Task 40 is therefore a
serviceability/admission boundary only; it does not add trace, connector,
jumper, cut, or generic repair gameplay.

## Task 41 — diagnostic solvability verifier and complexity evidence

Task 41 adds the family-agnostic `GeneratedDiagnosticSolvabilityContract`,
`GeneratedDiagnosticPlan`, route catalog, solver sample, evidence, and live
admission boundary. A normal generated challenge is not READY until the
rendered board has passed the same bounded diagnostic proof used by the
developer verifier. The proof operates on one unchanged topology/layout at a
time, enumerates the owner's admitted hypotheses, and uses real `PcbWorkbenchController`
probe targets, `InstrumentController` modes, `BoardPowerController` state,
player input operations, temporal waits, isolation, repair, and customer
retest. Voltage, resistance, continuity, and diode observations are produced
by CircuitJS; evidence records actual values and tolerances rather than labels
or scripted readings. Plan capability metadata is kept separate from the
execution trace: a declared isolation or meter capability is not reported as
executed unless the verifier actually performs it.

The current normal family corpus contains 14 hypotheses across LED 3,
diode 1, parallel 2, RC 2, NPN 3, and NMOS 3. Candidate groups are compared
pairwise using solver-derived signatures. Distinct candidates must have a
separating plan; candidates with the same observable/repair behavior must
share an explicit equivalent-repair class. `DIODE_SHORT` and NPN
`LOAD_PATH_OPEN` are excluded from normal player admission. The latter is
retained as a developer-only same-layout comparison against NPN C-E open so
the exclusion is evidence-backed rather than silently ignored.

Developer verification is isolated from the player workbench. Proof boards use
detached real renderers, and `CirSim` tracks attached workbench ownership so a
candidate cannot append duplicate player panels. `Task41SimulationSnapshot`
restores the exact generated owner and CircuitJS graph object references and
contents without re-running analysis. It also restores board-power bindings,
instrument and continuity-feedback state, physical modifications, runtime and
render counters (`myframes`, `mytime`, `myruntime`, `mydrawtime`, and CircuitElm
render globals), and the active UI/runtime flags. Normal rollback is
transactional with best-effort exception recovery; eight injected restore
stages are exercised by the developer verifier. Task 41 evidence is published
only on an explicit developer verification route and never in normal-player UI.

Task 43P-C2 checks the entire currently captured synchronous inventory,
including the resistance test current, diagnostic values, solver flags,
input/render bookkeeping, and measurement/verification state. It uses
null-safe string/rectangle value comparisons and the existing paired-NaN
double semantics. UI refresh and run/stop callbacks can alter geometry,
repaint/analysis flags, and instrument state; those captured values are
restored last before the immediate assertion. Scope-array identity is checked;
scope internals, nested physical/challenge/renderer state, callback cancellation,
and timer identity are not captured. This remains the detached-original-owner
proof model, not a complete same-owner transaction.

## A02 admission identity and seeded geometry contracts

`GeneratedFaultCandidate.isAdmitted()` owns normal eligibility: compatibility
and an admissible, non-null serviceability contract. The null-safe
`GeneratedFaultServiceabilityAdmission` population adapter is used by selection,
counting, owner counting, diagnostic enumeration and evidence validation. Empty
live populations fail. Forced developer selection is separate and cannot fill
normal proof coverage.

`GeneratedFault.getHypothesisKey()` length-frames family, fault type, physical
target, stable fault ID and canonical IEEE-754 healthy/effective value bits.
Seed, collection order,
runtime identity and geometry do not enter the key. Every duplicate admitted
key rejects deterministically, including identical records. The diagnostic
contract retains sorted exact keys independently of unique physical-owner
count. Task41 regenerates and checks the exact hypothesis and compares proved
keys to the contract, so two supported faults on one owner remain two hypotheses.

`PcbBoardLayout.getTraceBendCount()` compares direction signs using widened
coordinate differences. Segment length does not matter, immediate reversals
count, and repeated points are ignored without resetting the last direction.
Geometry validation rejects diagonals and degenerate segments. Current quality
admission, ranking and snapshot metrics use direction bends; the historical
raw-displacement branch is removed.

Prototype footprint origins are (0,0) and their pads are local. Placed origins
and pads use board coordinates. Algorithm 4's production connected-placement
helper solves `round(sum(w * (neighborWorldPad - candidateLocalPad)) / sum(w))`
for the new component origin. Only an empty usable-neighbor set uses the board
center. Widened differences, finite sums and checked integer range prevent
silent target overflow. Existing jitter draws, grid search, offsets, bounds,
routing and whole-board `compactToContent` translation follow this raw target.
Raw translation covariance is separate from final compaction normalization.

## Task 40/41 contract-hardening correction

The bounded correction after Task 41 keeps the accepted solver-backed proof and
hardens the serviceability contract before the next milestone. In
`GeneratedFaultServiceability` and `GeneratedDiagnosticPlan`, fault-clearing
repair actions are distinct from workflow/manipulation actions. For the current
catalog, `CATALOG_INSTALL` is the fault-clearing replacement primitive;
`RECONNECT_LEAD` is only a physical workflow/restoration operation. Reconnecting
a lifted C1 positive lead or Q1 gate lead, and reinstalling the original
`GeneratedFaultOwningPart`, therefore remain explicitly non-restoring paths.
The Task 40 verifier proves those negative cases through the live workbench and
then proves that a different correct catalog part reaches
`CORRECTLY_RESTORED` and passes `CUSTOMER_RETEST`.

`GeneratedActionVocabulary` is shared by the Task 40 and Task 41 executable
admission boundaries. Known/reserved IDs such as `RESTORE` and
connector-specific observation are not currently executable and cannot make a
normal candidate or plan admissible. Connector and trace repair gameplay is
unchanged and remains deferred.

`GeneratedDiagnosticExecutionTrace` records the meter modes, input/power
transitions, isolation operations, temporal waits, repair sequence, and
customer retest actually exercised by the proof. Evidence exposes those as
`executed*` fields alongside unambiguous `declared*` plan fields. The measured
depth is the sum of the distinct frozen-trace entries for executed meter modes,
input/power transitions, isolation actions, and temporal waits; repair and
retest are reachability evidence and are intentionally excluded. It is not
copied from the catalog's hand-authored plan depth, and the trace checks that
the published value still equals that formula. In particular, the RC plan may
declare remove/lift isolation capability while its current signature execution
performs no isolation, which is reported as zero executed isolation actions
rather than fabricated evidence.

Candidate equivalence now requires both solver-observation equivalence within
the defined sample tolerances and equivalent legal physical repair semantics
(owner, locus/path, terminal, and repair/workflow action sets). The negative
fixture rejects observationally identical candidates with different physical
owners instead of assigning them an `EQUIVALENT_REPAIR` class. The live
pre-READY gate, solver truth, unchanged topology/layout, detached snapshot /
restore, and player evidence privacy remain intact across all 13 normal routes.
Task 42 remains the next eligible roadmap milestone and was not started by this
correction.

## Task 42 — existing-family diagnostic diversity proof

Task 42 adds a second physical owner to the existing LED indicator family
without changing the PCB renderer or substituting UI readings for CircuitJS.
`GeneratedFaultType.LED_OPEN` uses a private `SwitchElm` in series with the
original `LEDElm`. `LedOpenFaultEffect` maps the board-facing LED1 anode to
the switch input and the board-facing cathode to the LED output. The original
`PhysicalLedPart` retains that binding and the private switch in its electrical
backing when it is removed or reinstalled; a catalog-acquired LED has a new
`LEDElm` and no generated-fault binding. The normal repair boundary is
therefore `REMOVE` → `CATALOG_INSTALL` → `CUSTOMER_RETEST`, with no hidden
reconnect or restore shortcut.

The LED fault is admitted through the same serviceability and diagnostic-plan
contracts as the existing R1 faults. Task 40 exercises wrong-owner R1 repair,
original-owner reinstall, and distinct correct LED replacement. Task 41 uses
the existing LED public pads plus in-circuit resistance to separate LED_OPEN,
R1 open, and R1 incorrect value from the solver, then performs real repair and
retest. The normal route count is derived from the admitted candidate corpus,
not a fixed expected-count assertion.

`GeneratedDiagnosticOwnerDiversity` is a derived contract metric. It is
computed from the distinct stable physical owner IDs of admitted candidates
and is revalidated with the solvability contract. The current normal corpus is
14 routes and has this derived shape:

| Family | Admitted routes | Physical owners | Classification |
| --- | ---: | --- | --- |
| LED | 3 | LED1, R1 | MULTI_OWNER_DIAGNOSTIC |
| Diode | 1 | D1 | GUIDED_EASY_SINGLE_OWNER |
| Parallel | 2 | R1 | GUIDED_EASY_SINGLE_OWNER |
| RC | 2 | C1 | GUIDED_EASY_SINGLE_OWNER |
| NPN | 3 | Q1, RB | MULTI_OWNER_DIAGNOSTIC |
| NMOS | 3 | Q1 | GUIDED_EASY_SINGLE_OWNER |

The LED Quick Play seed envelope is family-specific `{0, 2, 3, 4}` so the
new LED-owned route is reachable while the other legacy family envelopes and
their established seed mappings remain unchanged. Classification is not a
player-facing difficulty selector and no future topology/composition system
is introduced.

## Task 43R-1 — physical package contract and geometry identity

Task 43R-1 originally froze package-local physical geometry as an immutable
contract (contract version 2). Recovery correction 43R-2C revised the live
production geometry contract to version 3 for the escape correction described
below; the original version-2 history remains recorded in the task handoff.
`PhysicalPackageGeometry` owns body, connected and lifted
lead poses, pad geometry, body keep-out, routing courtyard, selection, drag,
and interaction surfaces. Board-pad probe surfaces and component-lead probe
surfaces are separate declarations; the package validator rejects overlap
within the full cross-terminal surface matrix, including peer board pads and
component-lead probes. Connected lead endpoints are terminal pad centers.
Lifted leads have a detached free endpoint outside the board-pad probe surface,
while their body attachment remains the connected body point. A placed geometry
object projects these immutable values by checked translation rather than
mutating package state.

`PhysicalPackage` owns stable package identity, ordered terminal IDs, internal
connectivity, the geometry-contract version, and a finite canonical catalog of
named variants. Axial resistor variants are exactly `SPAN_220`, `SPAN_240`,
and `SPAN_260`; axial diode variants are `SPAN_230` and `SPAN_250`; the
two-terminal connector declares base and `MIRROR_X` realizations. Each
placement retains its canonical package object, variant key, transform key,
and geometry version, and exposes an immutable
`PhysicalGeometryRealization` carrier. `PcbComponentPlacement.geometryFingerprint()`
includes those values and the declared loose/default variant, so translation
and layout identity cannot silently discard the selected physical realization.
`PhysicalPackage` owns the package definition/catalog/default;
`PcbComponentPlacement` owns the selected board realization.

The package declares the loose/default projection explicitly. The final
`PcbBoardLayout` binds each generated package-backed `PhysicalBoardSlot` to its
selected carrier, and the slot retains that carrier when its part is removed.
Each `PhysicalPart` binds its carrier once; lift, reconnect, remove, and
reinstall cannot change that realization. Replacement parts are new identities
and receive the slot carrier when installed. An unassigned loose projection
uses the package's declared default rather than inferring geometry from a
package ID. Current board components and component placements require explicit
canonical packages and package-backed geometry. Obsolete rejecting component-
placement overloads and implicit board-component package selection are removed.
Any separate developer-only pad fixtures still undergo the layout geometry gate.

The focused Task 43 verifier enumerates the package catalog and checks
determinism, terminal order, translation, canonical-object identity,
undeclared/foreign geometry rejection, malformed escape and detached lifted
endpoint/bounds/probe canaries, geometry-version identity, connector
orientation, generated family/topology agreement, and stable generated board
component/pad/net/semantic IDs plus runtime slot/part/terminal/endpoint/carrier
identity. A synthetic SPAN_260 axial-resistor lifecycle proof covers binding,
remove/reinstall, and rejection of a SPAN_220 rebind without adding electrical
nodes to a live board. No CircuitJS electrical topology changed; no measurement
endpoint identity changed; no generated fault semantics changed; no
stress/damage semantics changed; no existing physical repair operation
semantics were redesigned; physical slot installation now additionally
binds/enforces the approved immutable geometry realization.

The milestone boundary is intentionally staged. Task 43R-2 is strictly board
geometry consumers: layout realization, compaction, containment, and physical
net-connectivity validation. Task 43R-3 consumes installed geometry for board
rendering, selection, and board-pad/component-side probe interaction. Task
43R-4 covers loose-part rigid pose, loose rendering/hit testing/probing, and
the physical-part realization consumer lifecycle. These renderer, tray,
routing-consumer, and physical-part consumer slices remain deferred; 43R-1
freezes the contract without claiming that any of them is implemented.

## Task 43R-2 — board geometry consumers, compaction, and physical connectivity

Task 43R-2 closes the board/layout consumers of the frozen package geometry
contract. `PcbBoardLayout` now treats pad centers and trace-stroke segment
nodes as one physical graph. Trace-to-pad, trace-to-trace, and pad-to-pad
contacts are unioned only when they share a logical net; cross-net physical
contacts are rejected, and every logical multi-pad net must have one connected
physical component. Package-declared internal connectivity is applied
transitively, so a multi-terminal package can connect separate board pads
without fabricating trace copper. Orphan pads, disconnected islands, unknown
trace pads, endpoint-only shortcuts, and unrelated trace crossings are
rejected by the developer canaries.

Containment and occupied-bounds validation use the complete installed geometry:
body, body keep-out, routing courtyard, selection/drag envelope, pad/probe
surfaces, and connected or lifted component leads. Trace containment and
surface clearances use the full `TRACE_WIDTH` stroke. A trace may leave its
own endpoint pad through the declared endpoint escape, but it may not use a
pad center or zero-length segment as a connectivity shortcut or trespass
through another component's routing courtyard/silkscreen. The seeded router's
collision envelope mirrors this contract.

Compaction translates placements through checked rigid translation and keeps
the exact immutable `PhysicalGeometryRealization` object identity. Pads,
traces, labels, and bounds translate with checked arithmetic; the selected
package, variant, transform, geometry version, and realization fingerprint
therefore remain stable after compaction. Production validation also requires
the canonical package object rather than merely an equivalent package value.

`PcbR2DeveloperVerifier` provides positive canaries for two-, three-, branch-,
perpendicular-, transitive-package-, compaction-, and generated LED/diode/
parallel-family layouts, plus negative canaries for the rejected physical
contacts and surfaces above. `PcbLayoutDeveloperVerifier` keeps the remaining
NPN authored-route signatures as deferred failures while the completed RC and
NMOS fixed-layout proofs are hard gates. No fixed route coordinates, renderer,
tray, electrical graph, fault, stress/damage, probe, or Task 44 work is
included in 43R-2.

## Task 43R-2C — production escape geometry recovery correction

Recovery correction 43R-2C revises the physical geometry contract from the
historical R-2 version 2 to current contract version 3 before RC fixed-route
reconstruction. The correction changes only the declared full-width escape
lengths for four production geometry families: TO-92 NPN collector/emitter
and TO-92 NMOS drain/source increase from 32 to 36, while radial ceramic
capacitor terminals 1/2 and `THROUGH_HOLE_OUTPUT_HEADER_2` terminals 1/2
increase from 30 to 35. Package IDs, terminal order, canonical variant keys
and transforms, package flags, internal connectivity, and every other geometry
surface remain unchanged. `RcDelayGenerator` continues to bind J2 to
`THROUGH_HOLE_OUTPUT_HEADER_2` with its fixed `DEFAULT`/`IDENTITY` geometry;
it is not replaced by the input connector package.

The version bump is part of package/realization identity and therefore flows
through placement and footprint fingerprints, package-backed validation, and
physical lifecycle/rebinding checks. `PcbProductionEscapeDeveloperVerifier`
is invoked once by `PcbR2DeveloperVerifier`; it enumerates the live registered
package catalog while excluding developer-generic packages, requires the
current matrix of 13 canonical variants and 28 nonzero terminal escapes, and
validates package-backed long escape fixtures through the real
`PcbBoardLayout.validateGeometry` oracle. A version-3 negative canary shortens
exactly one corrected escape by one and requires the existing routing-courtyard
failure. No router, fixed route, component movement, validator, electrical,
measurement, fault, rendering, lifecycle, or Task 44 code is changed.

## Task 43R-3 — installed rendering, selection, and board/component probing

Task 43R-3 consumes the immutable package placement contract for the installed
board view. `PcbWorkbenchRenderer` obtains installed body, lead, selection,
pad, and probe geometry from the registered `PhysicalPartRenderer`; it does
not synthesize a second component shape for drawing, hit testing, or marker
placement. `PhysicalPartRenderContext` exposes the exact placed package
surfaces, and `PhysicalPartRenderTerminal` keeps board-pad and component-side
lead surfaces distinct.

For a connected lead, the board pad is the physical probe target and the
component-side lead is not exposed. Lifting a lead preserves the board-pad
target and exposes the detached component-side surface as a
`ComponentLeadProbeTarget`. Both surfaces use the provider-declared bounds and
points, so selection, hit testing, probe creation, and measurement markers
agree with the rendered geometry. Loose/tray projections remain outside this
slice and are deferred to 43R-4.

Installed probe targets capture the renderer's observed physical projection
epoch, mounted slot/part identity, physical package identity, stable terminal
binding, and CircuitJS measurement endpoint. Removal, replacement, lead-state
change, or slot association change invalidates stale targets. Renderer
selection is also cleared when the selected component is no longer the exact
part mounted in its slot. Same-part reinstall preserves the stable physical
part, terminal, and endpoint identities but produces a fresh target for the
new projection epoch; a replacement part has a distinct physical identity.
The binding endpoint remains authoritative across orientation-aware replacement
retargeting, so an installed reversed LED or diode can still be isolated and
measured through its component-side targets without a name-based endpoint
re-resolution.

`PhysicalPartRenderGeometry` returns defensive copies of mutable rectangles,
and the focused Task 43 verifier covers provider dispatch, connected/lifted
surface semantics, terminal identity, selection/hit/probe agreement, removal,
reinstall, replacement invalidation, and board/runtime identity preservation.
No CircuitJS electrical topology, measurement primitive, routing algorithm,
or controller mutation semantics changed in this slice.

## Task 43R-4 — loose rendering, probing, and physical-part lifecycle

Task 43R-4 closes the tray-side consumers of the immutable package realization
contract. `LoosePartPose` is the one package-private immutable presentation
carrier for a loose part. When a physical part has a bound
`PhysicalGeometryRealization`, the pose uses that exact realization and its
`PhysicalPackageGeometry`; an unbound replacement uses the explicit
package-owned default loose geometry. The tray renderer no longer invents
synthetic terminal positions or reads a second package shape.

The pose records source realization/geometry, physical orientation, polarity
mirror state, the required quarter-turn metadata, one positive uniform scale no
greater than one, a translation, and the fixed tray cell. Its transform order
is package-local point/rectangle, optional polarity mirror, optional clockwise
quarter-turn for connector/developer-generic vertical packages, one uniform
scale, then one translation into the tray cell. The scale fits the existing
three-row tray without changing tray dimensions or package-local identity.

`PhysicalPartRenderContext` projects every loose feature through that pose:
body, selection and drag envelopes, pads, probe surfaces, component-lead
probe bounds, connected lead body/end/bounds, terminal markers, and hit
geometry. `PhysicalPartRenderGeometry` is the provider-owned source shared by
loose drawing, selection, hit testing, marker placement, and probe creation.
It validates that visible bodies, leads, pads, probe surfaces, and markers are
contained by the declared interaction envelope. Loose lead stroke width is
scaled with the same pose and is clamped to its transformed lead bounds.

All registered physical providers participate in the same contract: axial
resistor and diode, through-hole LED, TO-92 NPN/NMOS, radial electrolytic and
ceramic capacitors, connectors, and the multi-terminal developer canaries.
Pagination clears a selection that is no longer visible and keeps hidden probe
targets invalidated and cleared after 43R-4C; it does not migrate identity to
another tray part. Removal, replacement, and reinstall preserve the R3 slot/part/
terminal/endpoint lifecycle rules: a bound carrier is retained for the same
physical part, an unbound replacement falls back to the package default, an
installed replacement binds its carrier, and a removed replacement uses that
carrier while retaining its distinct physical identity.

The R4 verifier exercises the package/provider matrix and rejects independent
terminal warps, non-uniform body warps, visible features outside hit geometry,
giant empty-tray hit regions, markers outside declared surfaces, and
body/terminal transform mismatches with explicit failure reasons. No routing,
board placement, CircuitJS electrical topology, measurement primitive, fault,
stress/damage, or replacement-catalog behavior changed.

## Task 43R-5 — RC fixed-layout reconstruction

Recovery slice 43R-5 replaces the stale authored RC copper route after the
version-3 package escape correction. `RcDelayPcbLayoutFactory` keeps the live
RC logical topology and every fixed component anchor unchanged: J1 at
`(50,150)`, R1 at `(200,90)`, C1 at `(700,70)`, J2 at `(900,160)`, R2 at
`(500,290)`, and C2 at `(200,300)`. J2 remains the typed
`THROUGH_HOLE_OUTPUT_HEADER_2` package with `DEFAULT`/`IDENTITY` geometry.
The route is derived from the generated pad centers and declared v3 escapes;
it does not move components or duplicate package geometry.

The global route witness contains two VIN branches from J1.1, three RC_OUT
branches from R1.2, and four GND branches from J1.2. VIN uses the R1.1 lane
at y=190/120 and the C2.1 lane at y=190/275. RC_OUT leaves the R1.2
escape, rises to the y=47 upper lane, and branches to C1.+ and J2.1; its
R2.1 branch drops through the span-specific x coordinate at y=290. GND uses
the lower y=400/y=365 trunk, then rises through the C1.- and J2.2 v3 upward
escapes at y=62; the C2.2 branch uses y=290 and the R2.2 branch uses the
lower return lane. The three R1/R2 axial spans (220, 240, 260) use the
approved finite branch forms, including the direct x=480 transition for
the 260/220 case, without duplicate or zero-length segments.

The route factory still runs the generic `PcbBoardLayout` oracle after
compaction. Compaction applies one checked rigid translation to all geometry
and uses the four existing seed-origin classes, so component/package
identity and route fingerprints remain deterministic while the board stays
content-fitted. The corrected C2 and J2 escape lengths are consumed from the
package pads rather than reintroduced as route constants.

The closed R5 witness covers all nine structural span combinations and all
four compaction-origin classes, with complete VIN/RC_OUT/GND physical
connectivity, full-width courtyard containment, unrelated-net clearance,
silkscreen/body/pad separation, route-quality limits, and deterministic
fingerprints. The in-app fixed-layout verifier reports `PASS:layout`. The
RC electrical/stored-energy browser route remains limited by the accepted
43R-4C renderer debt (`Renderer omitted disconnected component-side lead:
C1.+`); Task 40/41 corpus routes likewise stop at their deferred NPN fixed
layout. These are validation boundaries, not R5 route changes. No generic
validator, renderer, electrical model, fault model, NPN, NMOS, or Task 44
code changed.

## Task 43R-6 — NPN fixed-layout reconstruction

Recovery slice 43R-6 replaces the stale authored NPN copper route after the
version-3 package escape correction. `NpnLowSideSwitchPcbLayoutFactory`
preserves the live NPN topology, component anchors, package providers, and
CircuitJS node identities. The route is reconstructed globally from the
current pad centers and declared package escapes; no generic validator,
renderer, placement, geometry contract, or electrical behavior changed.

The fixed board has J1 at `(170,150)`, J2 at `(170,570)`, RLOAD at
`(330,100)`, RB at `(530,530)`, RPD at `(280,380)`, LED1 at `(620,140)`,
and Q1 at `(970,190)` before compaction. Each resistor selects one of the
three canonical axial spans `SPAN_220`, `SPAN_240`, or `SPAN_260`, so the
explicit structural matrix is 3 × 3 × 3 = 27 resistor tuples. The nine
authored traces are the two supply/control paths, load path, collector path,
two Q1-base branches, and the four-way J1.2 ground tree:

- `LOAD_SUPPLY`: J1.1 to RLOAD.1;
- `CONTROL`: J2.1 to RB.1;
- `LOAD_NODE`: RLOAD.2 to LED1.A;
- `COLLECTOR`: LED1.K to Q1.C;
- `BASE_RPD`: Q1.B to RPD.1;
- `BASE_RB`: Q1.B to RB.2;
- `GND_J1_J2`: J1.2 to J2.2;
- `GND_J1_RPD`: J1.2 to RPD.2;
- `GND_J1_Q1`: J1.2 to Q1.E.

The base routes use the upper y=36 lane and separate y=330/y=470 branches.
The ground tree uses the translated x=60/y=430 trunk, a y=440 RPD detour,
and the emitter branch's x=214 separation from the RPD branch. The paths
have no duplicate, zero-length, self-intersecting, or courtyard-crossing
segments; the closed witness records minimum distinct-net centerline
separation of 16 units. Compaction remains a checked rigid translation and
preserves package/variant identity, route membership, and deterministic
fingerprints across its four origin classes.

`NpnFixedLayoutDeveloperVerifier` executes all 27 canonical resistor tuples
across all four compaction-origin classes, for 108/108 cases. It uses the
live generator fixture, canonical package objects, exact nine-trace endpoint
and membership assertions, the real `PcbBoardLayout.validateGeometry`
oracle, deterministic duplicate fingerprints, and normalized translation
equivalence. The NPN ground-tree verifier now derives its checks from the
placed, compacted J1.2/J2.2 pads rather than stale absolute coordinates.
At the end of 43R-6, the build and developer outputs were
`PASS:NPN_FIXED_LAYOUT_MATRIX`, `PASS:npn`, and `PASS:task43`; the NMOS
fixed-layout frontier was then deferred to 43R-7.

## Task 43R-7 — NMOS fixed-layout reconstruction

Recovery slice 43R-7 replaces the abandoned NMOS authored copper route after
the version-3 package escape correction. `NmosLowSideSwitchPcbLayoutFactory`
preserves the live NMOS topology, fixed component anchors, canonical package
objects, stable board/component/pad/net identities, and CircuitJS endpoint
bindings. The route is derived from named pad centers and package-declared
escapes; no generic geometry, validator, electrical, measurement, fault,
stress, replacement, RC, NPN, or Task 44 implementation changed.

The approved un-compacted anchors are J1 `(80+s,80)`, J2 `(80+s,400)`, RLOAD
`(350+s,200)`, RPD `(300+s,320)`, LED1 `(500+s,70)`, and Q1 `(900+s,100)` on
the existing 1300x680 canvas, with `s=10*m` for four origin classes. RLOAD
and RPD independently select `SPAN_220`, `SPAN_240`, or `SPAN_260`. The eight
traces are inserted in this order: LOAD_SUPPLY, LOAD_NODE, DRAIN,
CONTROL_INPUT to RPD.1, CONTROL_INPUT to Q1.G, and the three J1.2-rooted GND
branches to J2.2, RPD.2, and Q1.S. The DRAIN upper lane is dynamically 20 units
right of the LOAD_NODE resistor escape lane. Q1 has no internal terminal
connectivity, so all three control/load-return unions are physical copper.

After labels and copper are added, the factory applies the established rigid
compaction contract `compactToContent(40+s, 30+(m%2)*10, 26)`, positions the
parts tray disjointly, and runs `validateGeometry`. The developer-only fixed
factory overload and `NmosFixedLayoutDeveloperVerifier` cover all nine
resistor tuples across all four origin classes, for exactly 36 cases. Each case
checks the coordinate witness, endpoint order, logical membership, real
physical-union oracle, package/escape parity, route quality, clearance,
deterministic duplicate fingerprints, and normalized origin-class geometry.

The normal in-app developer results are `PASS:NMOS_FIXED_LAYOUT_MATRIX`,
`PASS:layout`, `PASS:task43`, and `PASS:nmos` for the existing nine NMOS
electrical/control/mutation checks. 43R-8 is now the next eligible milestone;
it was not started here.

## Task 43R-5A — RC fixed-layout acceptance-proof closure

43R-5A is a corrective acceptance-proof slice, not a route reconstruction.
`RcDelayPcbLayoutFactory.create(TroubleshootBoard,long)` and the new
developer-only `createForDeveloperVerification` seam share one live private
`createLayout` path. Production retains the real seed and null resistor keys;
the finite developer path selects `SPAN_220`, `SPAN_240`, or `SPAN_260` for R1
and R2 while passing the variation mode as its seed for the unchanged
non-resistor provider choices. All six existing RC anchors, board dimensions,
trace coordinates, labels, compaction, parts-tray placement, and the final
`validateGeometry` call are unchanged. Explicit resistor realization uses only
the canonical `AXIAL_RESISTOR` package geometry variants.

`RcFixedLayoutDeveloperVerifier` is a hard Task 43 gate over exactly
`3 x 3 x 4 = 36` live cases. It validates the live RC board before the matrix,
the canonical package/variant/transform and physical surface identities, the
ordered nine-trace VIN/RC_OUT/GND witness, exact logical memberships, physical
union through the generic layout oracle, escape metadata, route quality,
deterministic full fingerprints, normalized origin-class geometry, seam
negative canaries, and production parity for seeds 0–3. Its successful result
is `PASS:RC_FIXED_LAYOUT_MATRIX:cases=36/36;variantTuples=9;originClasses=4`.
The two RC-specific deferred failures were removed from
`PcbLayoutDeveloperVerifier`; the existing NPN deferrals remain unchanged.

This correction does not claim Task 43 or 43R-8 complete. 43R-8 remains the
next unstarted acceptance/regression/cleanup milestone. The existing RC
electrical/stored-energy browser route may still report the accepted renderer
boundary for the disconnected C1 positive component-side lead; that is outside
this fixed-layout acceptance proof.

## Historical pre-acceptance record — Task 43R-4D — detached installed lead renderer/probe corrective closure

43R-4D classifies the remaining `Renderer omitted disconnected component-side
lead: C1.+` failure as an `IMPLEMENTATION_FAILURE` in the generic developer
render verifier's state dispatch. It is not a renderer geometry, package,
target-construction, endpoint, RC route, or electrical defect. A lifted lead
disconnects its CircuitJS connection while `PhysicalCapacitorPart` remains in
its `PhysicalBoardSlot`; `part.isInstalled()` and
`PhysicalPartRenderContext.isInstalledPartMounted()` therefore remain true.
Physical removal is a later slot operation: the installed part becomes null
and uninstalled, while the original part is projected through the loose/tray
provider. `ComponentPhysicalState.REMOVED` by itself is graph state and is not
physical mount authority.

The generic installed projection contract is now verified with the following
state distinction:

| State | Physical authority | Installed interaction |
| --- | --- | --- |
| `CONNECTED` | slot owns the installed part and the part is mounted | connected lead pose; `BoardPadProbeTarget`; no component-side target |
| `LEAD_LIFTED` | the same slot/part identity remains mounted while one or more electrical leads are disconnected | package-declared lifted pose; board pad remains probeable; detached lead exposes a distinct `ComponentLeadProbeTarget` and physical terminal endpoint |
| `REMOVED` | slot is empty and the part is uninstalled | installed component-side point/target/hit is absent; board pads remain; loose provider owns a fresh tray target |
| `REINSTALLED` | the same part/carrier/terminal/endpoint may be mounted again | stale installed targets remain invalid; a fresh projection target is required; fully connected reinstall exposes board-side targets only |

The candidate `PhysicalPartRenderDeveloperVerifier` derives mounted state from runtime
installed-part identity, slot identity, `part.isInstalled()`, and
`part.getBoardSlot()` independently of electrical connection state. Its
removed-state branch explicitly rejects an installed component-side point or
hit and then checks loose ownership. Its lifecycle canary prefers a
deterministically selected installed two-terminal resistor/non-capacitor (the
generated LED family's real `R1` path when available), with `C1` as the RC
fallback. The same helper exercises both terminal positions, including the
explicit RC `C1.+` regression while C1 remains mounted and lifted.

The detached loose-projection fixture assigns distinct electrical backing-wire
coordinates to each concurrently inserted canary part. Those coordinates do
not affect tray geometry or terminal identity; they prevent unrelated loose
parts from creating accidental shared nodes and parallel wire loops during
the real measurement and solver-restoration checks.

The canary preserves positive connected/lifted/reconnected/graph-only-removed
behavior and checks board-pad precedence, provider point/bounds and marker
agreement, non-overlapping board/component probe surfaces, target-class and
endpoint distinction, physical-part identity, stale-target invalidation,
physical removal and loose transfer, same-part reinstall freshness, wrong
physical identity, wrong component/pad binding, and replacement-endpoint
rejection. The replacement negative uses the existing generic catalog mutation
provider: the old lifted target must retain its original physical endpoint and
be invalid after a new physical part is installed, while the replacement gets
a new physical-part/terminal target. `BoardPadProbeTarget` continues to
represent the stable board endpoint; `ComponentLeadProbeTarget` represents the
mounted physical terminal endpoint. No production
renderer/context/provider/geometry/target class changed, and no synthetic
geometry or endpoint was introduced.

The verifier now also runs exactly two installed-path adversarial negatives from
a detached one-component fixture. `verifyInstalledProbeOverlapNegative` wraps
the standard installed provider with a mutable terminal copy whose same-
terminal board-pad and detached component probe surfaces completely collapse,
then invokes the real installed geometry and `PcbWorkbenchRenderer` hit path
over the collapsed surface. Every hit must remain a valid `BoardPadProbeTarget`
for the declared `boardPadId`; no valid component-side target may be exposed.
`verifyInstalledDetachedMarkerNegative` obtains the real installed projection
and exercises `PhysicalPartRenderTerminal` with a mutable copy whose detached
marker is outside its declared component-lead probe, requiring the exact
`Physical render component probe omits its center` rejection. The fixture swaps
only its detached instance/modification view for the duration and restores the
live simulation state; canonical package geometry and the live registry/tray,
selection, and power state are untouched.

This is an unaccepted Task 43 recovery correction candidate only. The source
build/link and static renderer-boundary check pass, but the mandatory
compiled-preview runtime routes could not run because the Edge harness was
blocked by WMI access denial and the in-app preview remained a blank GWT shell.
The initial independent final review identified the two installed-path negative
fixtures; this correction adds them, but no runtime acceptance is claimed and
no commit or push was authorized.
RC routing, electrical topology,
measurement/fault/stress/replacement behavior, NPN/NMOS routes, and Task 44
remain untouched. The production compile/link and static renderer-boundary
check pass in the current candidate; the compiled-preview route result could
not be claimed in this environment because the Edge harness's WMI process
inspection is denied and the in-app local preview remained at a blank GWT
bootstrap shell.

### Historical pre-final-review 43R-4D acceptance-evidence update — 2026-08-22

The preceding paragraph records the earlier blocked harness attempt. A clean
compiled `war/` was subsequently served at `127.0.0.1:3000` and exercised by
the supported in-app Browser. The final source/build and renderer-boundary
checks passed; the Task 43 route returned `PASS:task43`, the layout route
returned `PASS:layout`, RC returned `PASS:rc` for seeds 0/2/3, stored-energy
returned `PASS:stored-energy` for seeds 0/2/3, and the combined RC/stored-energy
route returned `PASS:rc`. No Browser error logs were observed. Visible
normal-player interaction also observed power toggle, R1 selection, lead-lift,
and reconnect state transitions.

The replacement-endpoint verifier negative is isolated to a disposable
generated board so catalog-acquired replacement parts cannot alter the live
board identity or inventory. 43R-4D remains pending the fresh independent
final Luna MAX review; no acceptance or commit is claimed by this update.

### 43R-4D final acceptance — 2026-08-22

The fresh independent read-only Luna MAX review returned `PASS`, so the
43R-4D installed renderer/probe closure is accepted. The final JDK 8/GWT
build, renderer boundary, Task 43 installed positive/negative verifier,
layout, RC seeds 0/2/3, stored-energy seeds 0/2/3, and combined RC/stored
runtime lanes passed through the clean supported in-app Browser route. Visible
normal-player power, selection, lead-lift, and reconnect transitions also
passed with no Browser error logs. 43R-8 is next eligible and remains
unstarted, and Task 44 remains blocked and unstarted.

## Historical Task 43R-3 corrective return — lifted component endpoint identity

The 43R-3 corrective return closes a verifier boundary defect exposed before
43R-8B. A mounted physical part owns stable `PhysicalPartTerminal` and
physical-part identity across lead lift, reconnect, graph-only removal,
physical removal, and same-part reinstall. The installed component-side
measurement target remains authoritative to the current
`GeneratedComponentConnectionBinding`, whose endpoint may be retargeted for
replacement and orientation-aware LED/diode installation.

The generated R1.1 path can hold two independently allocated
`CircuitPostMeasurementEndpoint` wrappers for the same CircuitJS element/post:
one from the physical part and one from the binding. Those wrappers are
electrically equivalent but are not Java-reference identical. The verifier now
uses its existing semantic post comparison only at that cross-owner boundary.
It still requires exact target-to-binding identity, physical part/terminal and
carrier identity, slot/mount state, lifecycle invalidation, board-pad
identity/separation, and replacement non-migration. No production renderer,
probe-target, binding, physical-terminal, measurement, fault, or loose-part
lifecycle behavior changed.

The corrective source/build, renderer-boundary, complete Task 43,
Task 39/40/41 regression routes, and independent read-only Luna MAX review
passed. The 43R-8B candidate remains preserved separately and is not part of
this correction. At that historical checkpoint, 43R-8B and Task 44 remained
unstarted; the later 43R-8B closure is documented below.

## Task 43R-8B — acceptance-infrastructure closure

43R-8B closes two acceptance-infrastructure gaps without changing the
electrical, lifecycle, or player-facing architecture. The general layout
verifier no longer swallows the two superseded NPN fixed-layout failures as
`DEFERRED`; current NPN geometry is a hard failure, while the independent
`NpnFixedLayoutDeveloperVerifier` remains the authoritative finite 108-case
proof.

The browser verifier includes a developer-only forced-negative Task 43 route
used to prove process integrity. After the real Task 43 aggregate runs, the
route deliberately publishes the normal
`FAIL:task43-forced-negative-canary` DOM state. The shell accepts only the
anchored, deliberate CDP diagnostic associated with that exact state, reports
`EXPECTED FAILURE`, and exits nonzero. Unexpected console or application
failures remain rejected, infrastructure failures remain distinct, and the
forced query is not a normal-player path or persistent board state. Ordinary
Task 43 remains a `PASS` route with exit `0`.

The acceptance-infrastructure build, renderer boundary, layout, NPN matrix,
Task 39/40/41, ordinary Task 43, forced-negative, post-negative, and
independent Luna MAX review gates passed. This section does not mark final
integrated 43R-8 acceptance complete; that remains the next eligible recovery
slice, and Task 44 remains blocked and unstarted.

## Task 43R-8 — final integrated acceptance

Final integrated 43R-8 closes the remaining Task 43 recovery orchestration
without changing the production electrical, PCB, package, or player-facing
architecture. The committed Task 41 correction remains the narrow production
contract repair: the developer-only diode-short generator path propagates
`includeDeveloperShort` into the generated scenario and candidate accounting.
Normal diode generation remains unchanged, and Task 41 continues to derive its
counts from admitted candidates rather than from a verifier-side exception.

The uncommitted acceptance candidate is verifier-only. Its integrated child
wrapper preserves the existing quoted nested PowerShell command and captures
the child success flag and numeric `$LASTEXITCODE` immediately after the child
command. A successful child, including natural script fall-through, maps to
exit `0`; an unsuccessful child with an explicit numeric exit preserves `1` or
`2`; an unsuccessful child with no numeric status maps to infrastructure exit
`2`. Expected-exit matching and positive-route `FAIL` rejection remain strict.
This keeps the forced-negative application canary distinct from missing-browser
infrastructure and prevents a successful child from being misclassified.

The final acceptance matrix passed the compiled local preview across the
geometry, layout, Task 39/40/41, RC/stored-energy, NPN/NMOS, LED/diode/parallel,
legacy, Quick Play, and normal-player routes. It included the forced-negative
expected exit `1`, missing BrowserPath expected exit `2`, and post-process
natural-success expected exit `0` canaries. Direct Task 41 and diode-short
regressions passed for the requested seeds. No Task 44 implementation was
started; Task 44 remains blocked and unstarted.

## Post-Task-43 Gate B — verifier isolation and mainline protection

The accepted Gate B implementation is the verifier-isolation and mainline-CI
baseline on top of the canonical post-Task-43 baseline
`9dc06141190da3a44ebe12015a4f5656f0f40ef5`. It is a
validation/infrastructure boundary only: CircuitJS remains electrical truth,
generated topology and PCB behavior remain unchanged, and no second solver or
synthetic meter/browser result was introduced. The implementation passed the
independent Reviewer, Foreman, and Sol Inspector gates and was published with
the completed Gate B task. At that historical publication checkpoint, Task 43P
was next eligible; current status is recorded in the section below.

### Per-run ownership model

`scripts/VerifierIsolation.psm1` is the single ownership implementation used by
all `scripts/verify-browser.ps1` route families, including the specialized
normal-player routes and `-Task43Integrated` child routes. Each invocation
creates a context with:

- an opaque GUID `runId` and a repository identity derived from the absolute
  script/repository root;
- a unique `%TEMP%\TroubleshootJS\verify\<repository>\<runId>` run root and
  manifest;
- a unique evidence directory, including a `run-<runId>` child when an
  explicit `-EvidenceDirectory` is supplied;
- collision-safe loopback port leases, with a global per-port named mutex and a
  run-scoped claim record held through bind and exact cleanup; ordinary ports
  `8888`, `8898`, `8899`, and `9876` are excluded from verifier allocation and
  are never treated as ownership evidence or allocator fallbacks;
- run-owned preview state/logs, process start identity, script/port identity,
  and the `/__tsj/verify-identity` handshake; or an explicitly supplied
  caller-owned preview that must prove the repository root, preview script,
  web root, protocol, and loopback port;
- a unique CDP port lease, profile below the run root, route/run markers,
  bounded target attachment including a route-deadline-bound WebSocket
  handshake, and recorded PID/start identity; and
- manifest records for ownership, PID/start identity, port, profile, target,
  evidence, leases, logs, and cleanup results.

Cleanup stops or deletes only resources whose run identity, path, process start
identity, command/script identity, and port/profile ownership remain provable.
It never broad-kills Edge, adopts a foreign preview, removes another run's
profile/evidence, or falls back to a shared fixed port/profile when allocation
or ownership proof fails. Unsafe ownership, target/port/profile mismatch,
timeout, tool, and cleanup errors are retained in the run manifest/evidence
and classified as verifier infrastructure failure.

Port allocation is an atomic retained claim, not an ephemeral-port probe. The
allocator first holds the candidate loopback bind while it acquires a global
per-port named mutex and creates an exact run-scoped claim record containing the
worktree, run, and claiming verifier PID/start identity. The mutex remains held
through the external preview/Edge bind and is released only by the same owner
after exact cleanup. A successful preview identity or CDP target bind changes
the manifest claim state to `bound`, records the exact listener PID/start
identity, and rejects a foreign listener. A competing process in another
worktree cannot acquire the requested port while that claim is held; an
abandoned or mismatched claim is never adopted. Claim-file and manifest
failures roll back the exact file, map entry, mutex ownership, and handle before
returning infrastructure failure; partial claim data is not adopted.

The Gate B competing-worktree canary launches a real Windows PowerShell child
with `System.Diagnostics.Process` stream capture. It waits, refreshes, proves
`HasExited`, and reads `ExitCode` using the Windows PowerShell 5.1-compatible
path; an unavailable exit code is infrastructure failure rather than a
contract pass. Expected infrastructure exit `2` with an observed `0` or `1`
is also infrastructure failure. The child reports a structured cleanup record
covering its manifest, lease ledger, profiles, claim paths, and exact-port
absence. Captured child output remains in the canary evidence until all owned
cleanup succeeds.

All verifier-started processes use the shared
`ConvertTo-VerifierWindowsArgument`/`Start-VerifierProcess` path (or the
equivalent redirected `ProcessStartInfo` path using the same argument
builder). This is the Windows PowerShell 5.1 command-line boundary for browser,
preview, and child-script/profile paths. The deterministic canary performs an
actual launch from temporary worktree and profile paths containing spaces and
proves termination before deleting that exact temporary root.

The shared command-line parser keeps exact Windows token boundaries for all
ownership markers. After a token is matched, path-valued identity values such
as `--user-data-dir` and `-File` are compared as absolute Windows paths with
separator, `.`/`..`, trailing-separator, and case differences normalized.
Opaque repository identity values remain ordinary exact values. The same
canonical path key is used for repository identity hashing, worktree/script/
profile/claim/run comparisons, preview state validation, stale-claim recovery,
and stop-preview checks. The final profile-quiescence scan uses that key, so a
late differently named helper using an equivalent foreign profile path blocks
deletion and lease release.

Listener inspection returns an explicit success/known/has-listeners result.
Nonzero, empty, malformed, or error-text netstat output, incomplete listener
records, and unknown listener PID/start identity are infrastructure failures;
they are never interpreted as proof that a port is free. A claim is released
only after exact loopback-listener absence is positively known. Browser profile
cleanup scopes the Win32 process snapshot to relevant browser executable
candidates and exact readable run/profile/remote-port markers. Irrelevant
PID-zero, null-command, or unrelated transient records do not invalidate the
run; every relevant candidate must still provide PID, parent PID, readable
command line, and current start identity. Missing, stale, inaccessible, or
changed relevant data retains the profile and claim, including when the
recorded browser PID is zero or gone. A PPID relationship alone never authorizes
termination: `Complete-VerifierBrowserSession` first establishes the canonical
session/run root and one immutable owner-root record; the browser root must
match the resolved `BrowserPath` by exact
current executable name and nonblank canonical `ExecutablePath`; an inferred
descendant must also expose a nonblank current `ExecutablePath` that canonically
matches an explicitly supported browser descendant executable identity, the verified current
PID/start/parent ancestry, and any
root-owned markers that it actually carries. Real Chromium/Edge renderer,
utility, GPU, and helper descendants are not required to repeat every root-only
verifier switch; markerless helpers are admissible only through that complete
ancestry plus executable proof. An unsupported executable, reparented/PID-reused
node, unknown identity, or conflicting marker is left running and the run is
retained as infrastructure failure. Once an owned root is being traversed, the
candidate graph is built from the complete process snapshot, so differently
named helpers cannot be filtered out before their exact identity is checked.
Immediately before each termination, the verifier re-queries the exact current
`Win32_Process` record and compares PID, parent PID, command line,
run/profile/remote-port markers, executable identity, and current start identity
with the discovery record. It stops only the revalidated process object; a PID
disappearance, replacement, access failure, or mismatch retains the run and
returns infrastructure failure.

The descendant policy also recognizes Edge's `identity_helper.exe` only at the
exact versioned sibling path derived from the configured `msedge.exe`. Both
files must have matching four-part versions, expected original filenames,
valid Microsoft signatures, and the same signer. Physical paths must have no
reparse ancestors. This companion must explicitly carry this run's profile,
the utility process type, the Windows app-ID service subtype, and the Windows
package-identity sandbox type. It still requires the complete current ancestry
and process identity proofs above. The browser root and listener identity
checks continue to require the configured browser executable itself.

The browser cleanup drain keeps the verified root alive while it repeatedly
captures a complete current process snapshot, expands exact root ancestry,
and stops verified descendants deepest-first. It requires a bounded fixed
point of empty graphs before stopping the root, then rechecks the complete
post-stop graph and exact children of every known parent. A late,
markerless, reparented, inaccessible, or otherwise unknown descendant blocks
release and retains the profile, claim, manifest, evidence, and run root; the
profile-bearing quiescence scan is never the sole cleanup proof. The
WMI-backed late-markerless canary creates a same-executable helper only after
the initial empty graph capture and asserts either fixed-point cleanup or a
retained typed infrastructure result. The root-alive markerless-helper and
root-gone retention canaries remain separate proofs.

Root disappearance is fail-closed. A two-view absence of the recorded browser
root is not a termination or descendant-cleanup proof: if the root is gone
before its complete descendant graph has been revalidated, the verifier skips
profile/claim/root deletion, marks the lease blocked, retains the manifest,
evidence, profile, and claim, and returns typed infrastructure exit `2`. The
only release path is a separately proven exact recovery after all owned
processes and listeners are absent; the verifier never broadens cleanup to
profile guesses or reused PIDs. The WMI-backed root-gone canary launches a
root plus a differently named markerless helper, signals the root to exit,
asserts that the helper and resources remain retained through the failed
cleanup/drain, and then recovers the fixture only after the helper's natural
exit. The normal root-alive canary separately preserves markerless
same-executable helper cleanup.

`Resolve-VerifierBrowserPath` is the one browser resolver used by the verifier
and the opt-in supplemental live ownership canary. It checks an explicit configured path, PATH,
`ProgramW6432`, `ProgramFiles`, `ProgramFiles (x86)`, and the supported local
Edge installation location. Missing browser or inaccessible process inspection
is infrastructure exit `2`, never a skipped or fabricated ownership pass. The
deterministic default driver proves markerless same-executable ancestry,
requires a nonblank descendant `ExecutablePath`, and rejects the missing-path,
different-name, reparented, and PID-replacement records. The separate opt-in
supplemental real-Edge canary launches the resolved Edge executable and proves
helper, profile, claim, listener, evidence, and run-root cleanup when WMI is
available. It returns typed infrastructure `2` without printing PASS when Edge
or WMI is unavailable. This canary supplements and does not replace required
visible Browser validation.

Every run-owned browser root and its paired CDP ledger entry carries a mandatory
nonblank, canonical resolved `BrowserPath` executable identity. The resolver is
threaded into the initial lease/manifest write and parent/child ledgers; a
missing, stale, or mismatched value fails infrastructure exit `2` before root
ownership, adoption, or termination can be attempted. The integrated ledger
reader independently requires the same identity on both sides of each browser
lease/profile relation. Caller-owned previews remain a separate verified,
non-owned class and do not acquire this browser-root cleanup obligation.

Run-owned previews receive both the run ID and a unique nonce. The identity
endpoint must echo both values, the recorded PID/start identity, and the port;
the verifier also checks the recorded command line for the exact script, run,
nonce, and port before it will stop the process. The process handle/PID is
recorded immediately after launch, before fallible start-identity capture. If
identity or delayed-bind proof is uncertain, cleanup refuses lease release and
retains the process record, claim, manifest, and evidence unless exact process
termination/absence and listener absence are proven. An explicitly supplied
caller-owned preview must be identity-verified but has no run ownership or
cleanup fields and is never adopted or killed. Its ledger and manifest proof
fields are checked as exact JSON Booleans: `identityVerified` and `callerOwned`
must be `true`, while the non-owned process/termination/listener proof fields
must carry their explicit not-applicable values; strings such as `"false"` or
`"true"`, numbers, and other truthy values are infrastructure failures. CDP transport/protocol errors,
deadline expiration, target/attach failures, and verifier harness failures use
the infrastructure classification; only a verified application `FAIL` or the
deliberate Task 43 negative marker uses application exit `1`.
The WebSocket handshake itself is cancellation-bound to the route deadline and
its socket is aborted/disposed on timeout or protocol failure. Explicit verifier
result data carrying `VerifierExitCode=2` is also infrastructure even if a
producer omitted the typed failure-kind marker; exit severity remains monotonic.

Context, evidence, lease, and initial-manifest setup is also inside the
infrastructure classification path. When a run root exists but setup cannot
finish, a minimal `setup-failure.json` is retained there when possible, and
cleanup refuses to touch paths whose ownership cannot be proven. Browser
profile cleanup always scans all process command lines for the exact profile,
including when the recorded browser PID is zero or stale; inspection failure
or a referencing process retains the profile/claim and returns infrastructure
failure. A final lease-ledger walk retries every still-owned lease after
partial startup/cleanup.

`Complete-VerifierRun` reports unsuccessful cleanup results instead of
swallowing them and drains every still-owned lease record. Port release first
persists a durable `releasing`/`os-released` state, then releases and disposes
the named mutex, and persists a `complete` + `delete-pending` tombstone before
removing the exact claim file. Only after exact deletion is proven does it
persist terminal `complete` + `released` state. After `os-released` or
`complete` is durable, recovery validates and removes only the exact old claim;
it does not require the port to be currently absent, because a newer legitimate
run may already have rebound it. Recovery with a missing claim plus the durable
marker is likewise idempotent and never deletes a newer claim.
injected release, disposal, post-delete interruption, final-manifest, or
claim-delete failures retain the tombstone for retry/diagnosis and cannot
report complete. Gate B canaries
retain their run roots, manifests, logs, and evidence whenever a cleanup
exception, uncertain ownership, live listener, or unreleased claim remains.
Listener startup/stop paths use exact PID/start and post-stop listener proof;
an uncertain child/process cleanup prevents recursive deletion. Recursive
canary-root deletion occurs only after the exact claim/profile/listener and
lease-ledger proofs succeed; the deterministic cleanup-retention canary
exercises a live-listener failure followed by a safe retry. Integrated child
routes receive a parent-visible ledger containing the child run root, manifest,
claim/profile ledger, and cleanup state. A timeout proves only the exact child
PID termination; if the child finally cannot be proven, its owned resources and
ledger remain retained rather than being broad-killed or recursively deleted.
For every normally terminated child, including a child whose expected result is
infrastructure exit `2`, the parent requires ledger state `completed` with
complete cleanup and released leases/profiles. The ledger reader requires
canonical run-root/manifest/evidence paths under the parent namespace, matching
run/worktree/repository identities in the child manifest, positive listener
absence for every released claim, no claim files, absent profiles, and complete
run-owned-server termination proof. It rejects malformed, foreign-path,
stale-claim, cleanup-failed, and completed-zero-resource ledgers unless the
zero-resource case has the real canonical manifest/evidence proof. Only the
explicit parent-timeout path may accept `started`/`resource-started` state, and
that path validates retained canonical manifest/evidence/claims/profiles before
returning infrastructure failure; it can never report success from an
incomplete ledger.
Completion flags are not accepted as proof: for every completed lease/server/
profile the reader independently re-queries the recorded PID/start/parent/
command identity where present, the exact loopback listener records, and the
relevant run/profile process graph. A missing, replaced, inaccessible, or
inconsistent query is infrastructure failure; a newer listener is treated as
port reuse only after the old identity is positively distinguished and is never
adopted or deleted. Ledger leases are limited to `preview`/`cdp`, use the exact
global mutex derived from a port in the `1..65535` range and the canonical
`<port>-<leaseId>.lease` claim path, and every active/nonterminal lease and
retained claim must carry a positive owner PID/start identity. Duplicate live
ports or derived mutexes are rejected even when IDs and claim paths differ;
same-port reuse is accepted only after a durable terminal release and no live
claim. Every browser profile is paired bijectively with a `cdp` lease (never a
`preview` lease) with the exact canonical profile, port, and run identity.
Run-owned server records must use `scripts\\preview.ps1`, the exact
`http://127.0.0.1:<port>` root, and direct `runRoot\\server` stdout/stderr logs.
An explicitly supplied caller-owned server is accepted only as a verified
non-owned record with exact repository root, `war` web root, identity protocol,
loopback root, and no process/lease/cleanup claim; it is never adopted or
killed. The deterministic ledger canary creates a real released lease, rejects
mutated cleanup flags, and exercises retained server records plus duplicate
live-port, invalid-port, owner-identity, wrong-profile-kind, caller-owned,
strict-Boolean ledger/manifest, custom-mutex, wrong-script,
non-loopback/path/query, wrong-port, and foreign-log variants.
Verifier and Gate B child/subprocess paths use bounded asynchronous
output/termination runners. The listener fallback routes `netstat.exe` through
a redirected, exact-PID runner; `build.ps1` uses its equivalent bounded
`ProcessStartInfo` wrapper for JDK/GWT while retaining stdout/stderr streaming
and logs. Successful exit/timeout canary assertions remove only their exact
temporary process namespaces; unexpected failures retain those logs/evidence.
A workflow-level timeout remains only a backstop.

The bounded subprocess runner captures positive creation-time ticks from its
retained `System.Diagnostics.Process` launch handle before starting output
readers. This launch-only boundary permits a naturally exited short-lived
child whose retained handle still provides its exact creation time. It never
adopts a process through a PID lookup. The shared ownership identity helper
continues to require a live process; numeric exit, complete output, exact
termination, and owned log cleanup still govern bounded-runner success.

Listener authorization and port-bind ownership proofs use one 500 ms monotonic
`Stopwatch.ElapsedTicks` budget per call, including the initial query or schema
inspection and every semantic authorization and current-process refresh.
Dependencies cannot return a positive proof after that deadline. The strict
port-bind query and bounded authorization refresh opt into the existing
validated netstat route through `-PreferNetstat`; ordinary listener callers
retain `Get-NetTCPConnection` as their primary provider. Both paths retain
exact current PID/start identity, listener schemas, and separate HTTP.sys
semantic authorization. Empty, malformed, failed, or otherwise unknown netstat
results remain infrastructure failures.

When every listener belongs to the exact browser root PID/start, a strictly
formed browser owner can omit the broad process snapshot during port binding
and downstream live listener authorization. Both boundaries use the same
eligibility predicate; each independently performs the existing PID-scoped
identity proof, which checks current process/start identity, executable, parent
PID/start, and run/profile/worktree/port markers. No positive live proof is
cached or transferred between calls. Descendant and mixed listener sets retain
their complete ancestry proof. This changes neither cleanup graph requirements
nor the total proof deadline.

Fixed-point browser cleanup pins a descendant's native process handle only
after complete live ownership proof. A module-private registry binds the
original drain scope, descendant record, Process object, native handle, and
immutable identity tuple. Copies or substituted objects cannot authorize
cleanup. If that exact handle later reports natural exit, its retained creation
time must still match and two independent current PID/WMI observations must
prove absence within one whole-call 500 ms monotonic budget. A live child still
requires the ordinary fresh ownership and exact-stop checks; an initially
unproved or missing child remains infrastructure failure. The scope releases
its retained handles on success and failure. Complete graph, root, listener,
profile, and claim cleanup requirements remain in force. This implementation's
current review and host-qualification status is recorded in the task report.

Repeated descendant discovery can encounter a child that was fully attested
in an earlier observation but has since exited. In that case the private
`Get-VerifierPreviouslyAttestedBrowserDescendantExit` helper reconciles the
candidate's exact parent/name/executable/command and any supplied start
identities against all bindings for that PID in the same live drain scope.
It returns only an original registered record after the existing retained-handle
and two-current-absence proof succeeds. Its whole-call 500 ms budget includes
the binding lookup and reconciliation. An initially missing or already-exited
child without that original capability still fails, as do altered capabilities,
identity changes, unavailable observations and late proof. The current parent
ancestry proof remains mandatory before admitting each candidate. The shared
live-process guard distinguishes an observed exit using its typed missing-PID
error; only that exact descendant's disappearance can consult a prior binding.
The Task 45 report records qualification of this bounded cleanup repair.

At already-selected missing-child failures, diagnostics include captured drain
and prior-attestation counts, sanitized Chromium process type/subtype, and
function names at the complete-snapshot boundary. These diagnostics add no
process-provider query or ownership authority and preserve the typed failure,
its PID and existing deadline/exit semantics.
The shared empty-command-line guard likewise reports validated child/parent PIDs,
active-scope and prior-binding counts, and up to twelve function names. Diagnostic
errors restore the original message before its unconditional infrastructure
failure. Counts describe captured state; they cannot establish ownership or exit.

For an attached browser, cleanup can request Edge's normal shutdown through a
new private browser-level CDP socket. The `/json/version` endpoint must resolve
to the exact leased loopback address/port and browser target. The owner record
must match the durable session. Current listener/root proofs and repeated full
descendant observations establish a stable set of retained identities before
`Browser.close`; any identity change fails closed. The wire reply must exactly
acknowledge that command. Each retained root/child handle then proves natural
exit, followed by the existing complete residual, profile, listener, and claim
checks. One 15-second monotonic budget includes preparation, transport, proof,
and resource disposal. Command attempts are recorded against immutable process
PID/start before sending; changing copied session labels cannot bypass them.
An unproven attempt blocks retry or force-stop fallback in that verifier process.
Unattached startup cleanup retains the descendant-first exact-stop path.
Unavailable preparation, malformed replies, late/unknown children, or failed
disposal preserve failure evidence and cannot qualify cleanup.

The 500 ms total proof budget is the current Task 43P trust-recovery acceptance
requirement. It bounds the complete observation/authorization attempt while
exact identity checks address PID reuse and changing ownership. It is not a
claim that Windows providers finish within that time on every host. Qualify the
actual query and ownership path on the selected host; a late or unknown proof
returns infrastructure exit `2`. Document measured provider limitations and
optimize the implementation within this budget. Changing the budget or its
coverage requires an explicit reviewed contract change, not a local timeout
increase to pass a gate.

The normal single-run developer workflow remains compatible: omit `-BaseUrl`
for an isolated run-owned preview, or pass the exact Preview root URL printed
by a running preview for an explicitly verified caller-owned server. The
Preview page URL is not a verifier BaseUrl; it is only the page-opening URL.
The legacy singleton
preview scripts remain caller-owned developer conveniences on their documented
ordinary ports; those ports are neither verifier allocator defaults nor proof
of ownership. The Gate B verifier does not adopt or stop caller-owned state.

### Exit and integrated-child contract

The verifier preserves the existing contract:

| Result | Process exit |
| --- | ---: |
| Verified application failure, including a genuine forced-negative Task 43 canary | `1` |
| Verified positive route | `0` |
| Browser/tool/port/profile/target/timeout/ownership/cleanup/toolchain infrastructure failure | `2` |

`-Task43Integrated` preserves expected child `0`, forced-negative child `1`,
and missing-browser/tool child `2`. A positive child that prints a `FAIL`
marker while exiting `0` is rejected as application failure. A child with an
unknown or unavailable failure status is infrastructure failure. The parent
does not convert a real application failure into a pass.

### CI and visible Browser boundary

`.github/workflows/windows-gate-b.yml` is the Windows mainline lane. It
explicitly selects Temurin JDK 8, verifies both `java` and `javac` report
version 8, runs the pinned GWT 2.7.0 compile path, asserts the generated
bootstrap/permutation artifacts, runs the renderer/provider boundary check,
and runs the parser, GWT XML, isolation, and 0/1/2 contract checks in
`scripts/verify-gate-b.ps1`. The exact job check name is
`Gate B Windows JDK8 deterministic verification`.

The compiled developer-attribute host owns a passive CDP DOM observer scoped to
the declared HTML node and exact document URL. It holds one selected local GWT
script request until HTML attachment, before application execution or job budgets
begin. Events avoid polling synchronous developer fixtures; acceptance still
requires bounded final state/report reads and stable backend document/HTML node
identities. Frontend versions reject stale queries; renewed handles do not imply
a different document. State/scope, observer, browser, read and cleanup errors stay
fatal. Owned route/DOM tasks and listeners close before session/context teardown.
This transport injects no app code and establishes no player visual/responsiveness proof.
Both consumed compiled/cold-screen hosts require a validated nonempty Windows
process inventory containing the runner for ownership and survivor checks.
Explicit WindowsPS/CIM errors terminate the query; bounded exit/stdout/stderr
diagnostics are retained. Unknown or incomplete inventories fail cleanup.


The default `verify-gate-b.ps1` invocation used by this job is deterministic
and nonvisual: it includes the deterministic isolation/ownership and contract
checks but intentionally does not invoke the live-Edge ownership canary. The
live-Edge proof is available only through the explicit
`-GateBRealEdgeOwnershipProbe` opt-in as a separate supplemental WMI/Edge
lane; its infrastructure exit `2` remains truthful and is not required to
make this deterministic check green. Neither lane replaces visible Browser
validation.

The workflow intentionally does not claim browser-bound visual verification
as headless or nonvisual CI. Required normal-player validation remains real,
visible Browser interaction through the supported in-app Browser boundary;
the CDP routes are supporting developer/regression evidence only. On a host
that denies Windows process command-line inspection, the profile ownership
canary reports an infrastructure limitation rather than fabricating a pass.
The Gate B driver maps required JDK selection, process/listener inspection,
setup, timeout, and harness failures to exit `2`; `-SkipJdkCheck` skips only the
JDK probe and does not waive the remaining infrastructure gates. Gate B is
accepted and published. Owner/admin configuration of `master` protection
remains an explicit external action and is not claimed here.

### Mainline protection — OWNER ACTION REQUIRED

The repository owner/admin must configure and then verify protection for
`master`: disallow force-push and branch deletion, require pull requests as
appropriate, and require the exact check
`Gate B Windows JDK8 deterministic verification` before merge. After the
workflow has produced a check, the owner must confirm that this exact job is
listed as required on a test pull request and record any GitHub-renamed check
context if the UI presents one. The Foreman observed that the current live
protection read was unavailable (`403 Resource not accessible by integration`);
preserved historical Gate A evidence records a separate earlier `401
Unauthorized` protection-read observation. These are time-separated evidence
observations, not a fabricated setting or an inference that protection exists.
The live workflows read was `404/not present`, master had no tracked workflow
at baseline, and recorded Actions runs were zero. No remote protection setting
was fabricated or mutated by Gate B.

## Current Task 43P evidence status

Task43P verification separates the historical baseline from the invocation's
candidate. `Task43PCandidateIdentity.ps1` freezes actual Git HEAD and validates
an explicitly supplied `-ExpectedCandidateSha`; an empty, malformed or mismatched
expectation fails closed. Source experiments pass the same SHA to the browser
child, and Gate B passes its frozen SHA to the source checks. Detached and
shallow CI checkouts use their actual checked-out HEAD. Historical `baselineSha`
is metadata; it makes no ancestry claim for a checkout without that history.

The wrapper records `candidateSha` separately and retains source/verifier hashes,
file counts, Git status and exact selected execution-tree fingerprints. Browser
repository capture checks the frozen invocation state across routes and after
cleanup. Disposable source/build roots remain separate from the wrapper's Git
checkout. The legacy forced-proof field `diagnosticBaselineHead` records the
candidate HEAD; its consumer compares it to the owning invocation, not a moving
literal. The [candidate handoff](task-evidence/task-43p/candidate-identity/README.md)
records focused checks, dependency reuse and the clean-HEAD receipt boundary.

C1 independently handles measurement removal, solver reconstruction, queued
power and synchronization; it retains primary/suppressed failures and visibly
isolates/stops an unproven graph. C2 asserts the supported Task41 snapshot
inventory, including `lastResistanceTestCurrent` with NaN-aware comparison,
and restores UI-sensitive captured values after refresh/restart.

The dedicated A–I route returns legitimate `0` with no open observations. Four
real measurement cases, seven cleanup canaries, non-default snapshot round trips,
the exact field sentinel and compiled omitted-assignment proof qualify. The
snapshot remains a fresh-candidate/detached-original proof; deep same-owner
transactions, generic epochs, timer identity and deep renderer/scope internals
are not covered.

Source experiments preflight all eleven anchors before compiling a selected
mutation. Gate B includes those eleven mutations and four restoration/rejection
canaries. Task43P's final page diagnostic runs before evidence capture; phase,
operation, timing and cleanup metadata diagnose failures without changing
ownership, the 500 ms proof budget, route deadlines or exit semantics.
The positive preflight BOM fixture verifies the actual `EF BB BF` bytes and
exact restoration. Its final test-only correction has fresh preflight/Gate B
proof; unchanged browser and compiled-source proof retains its original digests
under a separate dependency audit.

The [current reconciliation](research/TASK43P_RUNTIME_RECONCILIATION_2026-09-05.md)
and [acceptance index](task-evidence/task-43p/c1c2/acceptance-index.json) record the
build, Gate B, forced-first, A–I, eighteen physical fixtures, eleven compiled
falsifiers and visible LED3 proof, including reviewed dependency reuse. Failed
invocations retain their original status and separate cleanup dispositions.
Final packet review passed for the authorized publication and Owner Review handoff.
The owner subsequently approved `a5e8efa` and the bounded Tasks 44–45 sequence
on 2026-09-05. That approval does not certify runtime composition.

## Earlier Task 43P evidence status — before final runtime qualification

The current recovery candidate adds an opt-in `-Task43P -Task43PRuntime`
route with a fixed LED seed-3 entry board. Developer-only collectors exercise
existing mutation/meter/stress/stored-energy paths, one-shot exceptions inside
the real temporary-measurement implementation, paused customer completion,
fresh-session/reset ordering, and an actual scheduled repaint across an owner
switch. They restore the detached original owner and copy observations before
restoration. They do not implement production rollback or a new epoch owner.
The wrapper validates a separate run/route-bound `TSJ-TASK43P-RUNTIME-1`
packet. A complete observed application blocker returns `1`; missing or
contradictory evidence returns `2`, and any unproven cleanup overrides the
application result to `2`. This new route is under build/review qualification;
the historical partial route and evidence below do not establish its runtime
acceptance.

The evidence-only reconciliation pass is recorded in
[`docs/research/POST_TASK_43_INTEGRITY_RECONCILIATION.md`](research/POST_TASK_43_INTEGRITY_RECONCILIATION.md).
No production behavior changed in that pass. The supported Task 41 proof
boundary is Option A: evaluate fresh candidate boards with the original
workbench detached and restore the original owner. Option B, same-owner
nested transactional mutation, is unsupported.

Lifecycle settlement/epoch behavior, the independent physical
raw-copper/rendered-pad/solver triad, multi-owner rollback, active-measurement
cleanup, public-action reachability versus direct dispatch, and a complete
owner/state digest remain follow-ups. The evidence packet is not an acceptance
or unlock: missing runtime A-I lanes and the independent physical triad block
Owner Review; Task 43P acceptance is pending, and Task 44 remains blocked and
unstarted.

### Task 43P developer-only candidate route

The 2026-08-29 uncommitted repair candidate starts from published baseline
`20f83535163070a0688fcc0958715e6bc827d445` and retains a narrow query-gated route,
`tsjVerifyTask43P`, at the existing generated-board verification settlement
seam. `Task43PDeveloperVerifier` reads current lifecycle/owner state and
publishes bounded structured evidence; it does not become a runtime owner and
does not add a request, board, or session epoch. Its verifier-design state
fingerprint is evidence of current state, not a repository claim, rollback, or
transaction guarantee.

`GeneratedBoardPhysicalTruthDeveloperVerifier` is intentionally authored outside the
production board-binding and renderer metadata. It gathers independent raw
logical-board, raw `PcbTraceGeometry`, package, renderer, and live CircuitJS
post observations into source snapshots. One canonical validator performs
set-based completeness first, checks every trace endpoint, checks exact
package terminals/catalog pairs (including the mirrored connector realization),
and derives solver net membership from the independent manifest/raw board
rather than the binding-table net resolver. Positive observations and all
negative fixtures, including omitted-terminal, use that same validator.
The wrapper captures the DOM evidence attribute into a run-owned manifest and
owns the actual baseline/HEAD, dirty state, source SHA-256, file count, and
evidence path; Java/GWT repository-provenance fields are rejected.

Task 43P can explicitly select `-Task43PStartupSettleMilliseconds` (default
zero, maximum 45000) to let a fresh Edge profile mature before application
navigation. The wrapper uses a bounded CDP Promise, requires the complete
owned `about:blank` document, preserves the existing route deadline, and
records the selected duration in its evidence. This timing condition does
not relax current process identity, listener, or exact cleanup requirements.

`scripts/verify-task43p-source-experiments.ps1` mutates only isolated
disposable copies for renderer-only `J1.1 +20px`, raw-copper endpoint-gap
through the `GeneratedBoardInstance`/`PcbTraceGeometry` layout data, and
solver-binding/post redirection through `BoardSimulationBindings`. It records
exact byte hashes and restoration plus repository-state identity, compiles all
five GWT permutations, and attempts the compiled extraction route. The latest
three targeted runs each compiled with exit `0`, attempted runtime extraction,
and returned exit `2` because this host cannot construct
`System.Net.HttpListener`; the disposable preview was stopped and no
repository mutation remained. Browser-blocked experiments remain
`UNPROVEN`; disposable outcomes are not visible-browser acceptance evidence.

After the final wrapper hardening and validation, its repository-state audit
still showed the published baseline HEAD, source/verifier digest
`77d722d6ae2787ba7ed80bd3f28c9728f7bb0f2ec741ee18d4579c94fb01f3bf`, and
file count `855`; no committed-tree mutation was introduced.

The route emits explicit `PARTIAL`/`UNPROVEN` A-I statuses and returns exit 2
until the missing runtime sequences are independently proven. The current
Coder run could not reach the page because WMI denied exact browser ownership
and cleanup inspection; no runtime evidence is claimed. This developer route
is supplemental regression evidence, not visible built-in `@Browser` proof.

### Task 43P delta remediation — disposable ownership and fail-closed schema

**2026-09-05 source-negative protocol:** The current nine-case source harness
selects one compiled disposable family/seed for each mutation. The preview's
HTTP identity must equal the exact PID/start tuple from its launch handle,
and the current process/script/port is revalidated before the browser child.
Cleanup retains that original tuple and separately proves listener absence.
The wrapper's source-negative route accepts only the case's exact DOM marker
and validated Java diagnostic bound to nonce/run/route/request/execution and
experiment identity. It writes separate durable proof after final verifier
cleanup. The harness additionally requires matching original/mutated hashes,
compiled provenance, actual child exit `1`, exact source restoration, unchanged
repository state, and successful cleanup/evidence persistence. Any uncertainty
or late error remains `2`; the sequence stops and retains failed evidence.
These source outcomes do not replace normal A-I or visible Browser acceptance.
An optional exact `-Task43PFamily` selector limits focused normal runs; the
default six-family corpus remains unchanged. NMOS `RPD.2` is independently
expected to bind to `GroundElm` post 0; this corrects a manifest regression
without altering the generator or electrical graph.

The source-experiment harness now starts and identifies each disposable
preview from the same isolated compiled tree whose source mutation produced
the `war` output. It passes the disposable repository, web, and script roots
explicitly to the repository wrapper; the wrapper uses those roots only for
the execution surface and continues to own actual checkout provenance.
Renderer, raw-copper, and solver producer mutations remain separate,
byte-restored experiments.

The physical validator compares raw logical net-ID sets before terminal
iteration, including empty extra nets. Its solver phase re-fetches each live
simulation endpoint and requires exact element/post identity with the retained
detachable binding endpoint or fixed-generated physical-part terminal endpoint;
detachable-connection geometry is required only for detachable pads. The
negative sorts source observations and prefers a same-node/different-element
collision before using independent class/post/node incompatibility. Java
Task 43P evidence is accepted only through a complete exact nested schema,
so unknown repository-authority aliases fail before persistence. The current
host still prevents all three runtime experiments at the unsupported
`System.Net.HttpListener` preview boundary, before disposable identity
completion. Their records prove the runtime call was paired with the mutated
source bytes, but their compile/runtime-attempt and restoration results remain
`UNPROVEN`/exit `2`, not acceptance evidence. The latest combined record is
`task43p-source-experiments-1ee260b7a3c94b609830e475f3dc4491.json`.

## Task 43P final remediation corpus and NPN audit — 2026-08-30

The NPN physical manifest was re-audited against the current generator and
records all 15 terminals: `J1.1` is `LOAD_SUPPLY / WireElm / 0` and `LED1.K`
is `COLLECTOR / WireElm / 0`, with the other 13 NPN terminals unchanged and
reconciled to board, package, and solver bindings. Across the six families,
the independent manifest contains 64 terminals in total (`6 + 8 + 12 + 15 +
13 + 10`). No generator, CircuitJS, gameplay, or repair behavior was changed.

The disposable source harness now covers nine separately recorded producer
paths: renderer pad offset, renderer lead offset, raw-copper endpoint gap,
raw logical-net mismatch, fixed and detachable solver identity redirects,
package/mirror transform mismatch, internally self-consistent logical-pad
remapping, and omitted manifest terminal. Each case compiles all five OBF
permutations and attempts the matching disposable-root runtime route while
the mutated source is present. The combined record is
`task43p-source-experiments-027ac10835a24e31a91625b9bbcfee85.json`.

All nine compile results are exit `0`; all nine runtime results are exit
`2`/`UNPROVEN` before preview identity because this host cannot construct
`System.Net.HttpListener`. Each case records exact source-byte restoration,
unchanged wrapper-owned HEAD/status/source digest/file count, and stopped
preview proof with zero cleanup errors. The wrapper's repository-state scan
and route-failure boundary now convert repository/evidence file, process,
transport, timeout, and ownership uncertainty to typed infrastructure exit
`2`; strict nested Java evidence schema validation rejects unknown or aliased
repository-authority properties before persistence. No runtime mutation
rejection or visible `@Browser` acceptance is claimed.

## Task 43P fixed-part solver endpoint boundary — 2026-08-30

The solver proof now resolves a retained producer endpoint for every manifest
pad. A detachable pad uses
`GeneratedComponentConnectionBinding.getBoardEndpoint()` from the exact
component/pad binding and retains the existing detachable connection-element
ownership/geometry check. A pad without a detachable binding uses the installed
`FIXED_GENERATED` physical part and its `PhysicalPartTerminal` endpoint (the
foundation factory captures this endpoint for fixed foundation parts); it
requires fixed-generated provenance, the expected mounted component slot, and
exact manifest/package/terminal identity. A mutable replacement cannot satisfy
this no-binding path.

Each live `BoardSimulationBindings.getEndpoint(padId)` result is compared with
that retained endpoint by exact `CircuitElm` identity and post index. The
independent manifest/raw-board class, post, net, node, ownership, and finite
reading checks remain in force, as does distinct-net node separation. Fixed
pads do not fabricate detachable geometry. The disposable solver mutation
preserves the first J1.1 read used by fixed-part construction and redirects a
later live binding read, so its expected endpoint remains the retained
producer object rather than an alias of the mutation.

The refreshed source record is
`<OS-temp>/TroubleshootJS\\verify\\task43p-source-experiments\\task43p-source-experiments-a1e8de2ba420464086e03d52a6b70147.json`.
Its renderer, raw-copper, and solver mutations each compiled with exit `0`,
attempted the matching disposable-root runtime route, and returned exit `2` /
`UNPROVEN` at the unsupported `System.Net.HttpListener` preview boundary.
Exact source restoration and unchanged repository state were proven; no
runtime mutation rejection or visible `@Browser` acceptance is claimed.

## Task 43P retained board-endpoint oracle correction — 2026-08-30

`GeneratedBoardInstance` now captures a separate immutable
`GeneratedBoardEndpointOracle` directly from the authoritative board binding
map at the generated-board composition boundary. The capture occurs before
composition validation marks the instance ready for the developer-only live
lookup experiment seam. It is not a Git, source, or repository claim and is
not used by normal gameplay or CircuitJS behavior. Every Task 43P solver pad
uses this retained board endpoint as the expected identity. Detachable pads
must also match the exact `GeneratedComponentConnectionBinding` board endpoint
and its connection-element geometry. Non-detachable pads use the board oracle;
their installed `FIXED_GENERATED` part is checked for mounted component,
package, and terminal identity, with an endpoint cross-check only for
`FixedPhysicalPart` foundation parts. Internal fixed NPN/NMOS LED and resistor
terminals therefore remain component-side checks rather than board-endpoint
substitutes.

The source corpus's detachable solver case targets actual RC `C1.+`, not fixed
RC `R1.1`; fixed J1.1 remains a separate identity mutation. The live
`BoardSimulationBindings` redirect is enabled only after the retained oracle
has been captured and composition validation has completed, so a reachable
runtime would exercise the canonical verifier against a genuinely independent
expected endpoint. The latest nine-case record is
`<OS-temp>/TroubleshootJS\\verify\\task43p-source-experiments\\task43p-source-experiments-a702ea7b3abe44c4853d146daccb360e.json`:
all nine OBF compiles exit `0`, all nine runtime attempts exit `2`/UNPROVEN at
the unsupported `System.Net.HttpListener` preview boundary, and every case
records exact restoration, unchanged HEAD/status/source digest/file count,
stopped preview cleanup, and zero cleanup errors. No runtime or visible
`@Browser` acceptance is claimed.


## A09 production diagnostic providers (accepted after post-push review)

Normal admission now calls `GeneratedDiagnosticProofService`, not
`Task41DeveloperVerifier`. Historical Task41 descriptions above refer to the
retained proof corpus and isolation substrate, not the current production family
dispatch. Implementation commit `eee65df0e4fd45bc4547ee9639d6a05be1ba6d06`
was published and accepted by the owner after the post-push chat review on
2026-09-11. Native player diagnosis/repair/retest is complete. Earlier quota-limited
Luna/Reserve attempts remain historical, not successful independent reviews; see
`task-evidence/A09/README.md` for the acceptance record and retained evidence.

Each leaf generator explicitly contributes a `GeneratedDiagnosticProvider`.
The composed controlled-indicator provider derives its program from the resolved
channel namespace and owns exact immutable-request replay. Providers declare
public observations, legal replacement recipes and hypothesis reconstruction.
The production coordinator contains no family registry/generator fallback.

`GeneratedDiagnosticProgram` is bounded immutable data, not live callbacks.
It is frozen before hypothesis enumeration and contains semantic probes, public
inputs, instrument modes, power transitions and bounded waits, without a selected
fault, hidden answer, solver node identity or runtime handle. Every replay must
preserve the canonical program, recipe realization, physical layout, full
hypothesis population and reachable repair semantics. Actual owner catalogs and
bindings reject unavailable declared inputs/probes instead of silently skipping them.

The executor uses real player operations, electrical meters and CircuitJS
settlement. The service physically removes/replaces the part while unpowered,
repowers and performs device-level customer retest. Existing bounded snapshot
infrastructure restores the exact original owner. Private proof graphs must be
disjoint from that player owner and all previous private graphs. Failed cleanup
cannot produce an admission success receipt.

Resistance observations now distinguish NUMERIC from explicit OVER_RANGE (OL)
outcomes. Finite readings above the player meter's 10 MOhm range and genuine
open circuits are the same nonnumeric result; no hidden current or resistance
value can establish diagnostic separation. NaN, negative readings and incomplete
measurements fail closed rather than becoming OL. In-range values and tolerances,
the player display and CircuitJS physics are unchanged. Task41's independent
comparison and evidence serialization preserve the same outcome distinction.

`GeneratedDiagnosticEquivalence` compares actual sample schemas and observations.
Identical observations require equivalent reachable physical repair. Missing or
unexecuted repairs, empty/foreign/duplicate proofs, answer-dependent observation
schemas and non-transitive tolerance chains are rejected. Different mechanisms
on the same physical owner retain distinct canonical hypothesis identities.

`GeneratedDiagnosticProofReceipt` records one completed, restored admission
attempt. The originating controller consumes its token once and checks exact
owner/controller, provider/program and contract identities. Stored evidence is
historical evidence for that owner, not acceptance authority for a later board.
This is a trusted compiled-provider boundary, not an arbitrary executable-plugin
sandbox. A10 adds resumable scheduling, cancellation, deterministic budgets and
immutable-plan caching above this boundary; its current qualification is recorded
at the top of this document. Proof receipts remain specific to their issuing owner.

## D01 diagnostic partitions and value-only reuse

`GeneratedDiagnosticContextKey` is derived from the complete immutable
`GenerationDependencyContext`, including model/element declarations, source
state, declared temporal cache recipe/model epoch, physical realization,
diagnostic program and repair catalog. It is not a hash-only key and carries its
current interpretation version (dependency-v16/dump-model-v5 after the E02/E04
electrical and physical repair). `GeneratedDiagnosticProofCache` stores only
validated immutable evidence and partition values—never a solver, controller,
graph, instrument state or published owner. A warm hit first repeats current
structural admission and then issues a fresh owner/controller-bound receipt; a
changed context cannot reuse a prior value artifact.

  A cold serial publication and its warm reuse retain different operation
  receipts by design: the HYPOTHESES stage reports the real full solver work on
  a miss and one reuse unit on a hit. Qualification compares the complete
  retained diagnostic value (context, partition, repair semantics and exact
  samples) separately, so it does not erase that operational provenance.

`GeneratedDiagnosticPartitionPlan` is built over the full canonical admitted
population and rejects duplicate, missing, foreign, reordered or sampled
evidence. It contains a static executable decision graph over retained values:
`validateExecutableProgram()` checks the declared program and
`validateEvidenceRoutes()` applies canonical samples in deterministic order.
  It never reopens a graph, meter, solver, controller or owner for a second live
  decision audit. `GeneratedDiagnosticObservationExecutor` performs the complete
serial production program; that serial population remains the admission oracle.
Every retained hypothesis still has serial observations and a genuine
repair/retest witness.

  RC healthy-reference readings remain bit-exact solved outputs in the proof
  receipt, not cache inputs. The value-only cache context uses the declared
  temporal recipe/model/cache epoch rather than bucketed volatile readings. The
  coordinator separately retains the exact raw temporal dependency for a candidate
  and rejects a change before proof or publication. Thus fresh equivalent owners
  can reuse value evidence without a sampling edge becoming a new model identity,
  while same-owner mutation still fails closed.

The coordinator captures the key at its immutable manifest boundary, uses the
existing resumable serial proof on a cold miss, and stores only after successful
publication. A10's compiled verifier reports bounded cold/warm rows for RB15,
the larger controlled-indicator fixture, and the E04 direct/hysteretic fixtures;
  the independent report reader checks complete population, work, receipt and
cache provenance rather than comparing noisy wall-clock speedups.
[Qualification](task-evidence/D01/README.md).

## E06 converter fidelity ownership

`E06ConverterContract` defines the immutable, bounded isolated-converter pilot.
`E06ConverterFixtures` constructs matched actual detailed and averaged solver
graphs with shared external source, storage, filtering, load and opto feedback.
`E06PwmControllerElm` owns accepted-step startup/enable/PI state, finite gate
ports and actual primary-powered bias. The fixture's bounded switch channels are private
to the reference fixture; the global MOSFET implementation is unchanged.
`E06AveragedConverterElm` owns separate primary/secondary connectivity, coupled
nonlinear port currents, actual input-power accounting and the shared control
semantics. No implicit ground or ideal output source bridges the domains.

The accepted E06 decision selects one opaque averaged hidden-stage package for
Q60 integration. External components remain causal. The pilot is not yet a
canonical physical provider or save/load format and is unavailable to normal
family admission. It supplies no synthetic gate/switch/winding observations.
Detailed 2 kHz switching remains solver-only; the player bandwidth is unchanged.
Numerical damping, terminal-current accounting limits, retained charge, failed
attempts and unsupported physics are explicit in the
[E06 evidence](task-evidence/E06/README.md).

`E06ConverterDeveloperVerifier` is available only behind the existing developer
query boundary. It executes fresh graphs in bounded deferred batches and uses
`PrivateSolverContext`/Task41 restoration before disposing detached elements.
The maintained native E06 suite covers actual energy, reference, fault and
cleanup behavior; its narrow scratch adapters avoid JVM/GWT construction gaps.
Actual compiled checks exercise the unchanged production factory/chip paths.
No global admission, iteration, generation, instrument or readiness limit changes.

The shared Inductor helper separates committed current from Newton trial
current. setup/reset initialize both; startIteration restores committed current
before stamping, and stepFinished commits only an accepted step. InductorElm,
RelayElm and DCMotorElm synchronize their live aliases before control decisions.
This preserves current history across timestep rejection without changing the
companion equations. The RL TRAP/BE and relay retry regression passes against
independent fine-step controls. Capacitor, transformer and motor-angle rollback
are outside this correction; no general solver-transaction claim is made.

The E02 regulator explicitly vetoes convergence for every bounded Newton
tangent. Its positive-input envelope check is deferred during such a trial;
an unbounded trial above the unchanged ceiling throws before accepted time.
No terminal law, tolerance or source envelope is widened. The real-source
negative checks assert unchanged accepted time, step count and callbacks.

RB56 verification hashes full GenerationReceipt canonical bytes through a
typed bounded entrypoint in the existing SHA owner. The complete dependency
context allows 2 Mi UTF-16 units; request and individual field limits remain
64 Ki / 256 Ki. Context-key framing adds its unchanged 30-character prefix.
Receipt manifests allow 1 Mi, dependencies 2 Mi, each of six stages 2 Mi + 128,
and the framed aggregate 1 Mi + 7 * 2 Mi + 2048. Typed context hashing consumes
the complete key. Ordinary session hashing retains its 1 Mi limit. Canonical
bytes, digest format and receipt issuer/owner validation remain unchanged;
no private canonical text is exported and the digest is not authentication.
Actual 55-part capture requires 1,206,292 characters; its full capture and
hash, tail mutation, new-bound rejection and current D01 checks pass natively.
This corrects the measured old-bound failure; final compiled proof is pending.

## E07 555 timer family ownership

`Timer555Generator` owns the `TIMER_555` leaf family: seed parity selects a
free-running flasher (astable RA/RB/C1) or a START-triggered pulse
(monostable RA/C1, off-board momentary switch through connector J2). U1 is the
stock CircuitJS `TimerElm` in the new `TIMER_SIP_8` physical package, so timing
is the solver's comparator/latch/discharge behavior, not a family model.
`GenerationDependencyContext` fingerprints the 555 dump (type 165) without its
live OUT latch voltage. `Timer555Specification` makes U1 an ordinary typed
service part (`PhysicalServicePart` and `ServiceableBoardConstruction`). Each
pin has stationary copper and a detachable lead, and the catalog replacement is
a fresh dump-form `TimerElm`. Timing is sampled at the OUT pad copper, so it
stays valid after a chip swap.

`Timer555TemporalBehavior` owns timing evidence. Each profile power-cycles the
board and samples the solved U1.OUT − J1.2 voltage every 2 ms of solver time
(`CirSim.advanceGeneratedTemporalProfileSampled`). The flasher period is the mean
rise spacing after a 0.5 s start-up blank; the pulse width is rise to fall after
a real START contact closure at 0.25 s. The HEALTHY profile captures the
reference and applies the declared solver recipe (100 µs maximum step,
adaptive). Later profiles and live play require that recipe. Within ±12 % of the
reference is healthy; edges closer than 10 ms are reported as too fast with no
timing value, so aliasing is never shown as a measured frequency.
`Timer555FamilyState` exposes the player START operation and the resumable
customer retest. `Timer555DiagnosticProvider` declares the hidden solvability
program (DC readings plus RA/C1 resistance). Faults are RA off-value, RA open
and C1 short. The workbench shows board-owned operations both in the ticket and
as direct toolbar buttons (`PcbWorkbenchController.boardControls`).
See [E07 evidence](task-evidence/E07/README.md).

Families with latched inputs (relay, NPN, NMOS, sensor, controlled indicator,
RB30/RB56) also implement the optional `GeneratedActiveInputOperations`. It
reads the family's own command state and only tells the workbench which input
button to mark as applied (`is-active`, `aria-pressed`); it never sets inputs.
Momentary operations such as START stay plain buttons. A plain click on a loose
tray part opens the same component menu as a right-click, with its Install
targets, and the tray drawer captions each part "Removed part" or "New part"
from `PhysicalPart.isOriginal()`. Probe targets survive mode changes, but
`InstrumentController.draw` hides the markers while no probing mode is
selected. See [playability pass](task-evidence/playability-pass/README.md).

## Q60 implemented RB56 ownership and qualification boundary

`CirSim` retains one authoritative typed `WireInfo[]`. A local vector still
builds the original sorted dependency closure; the array is published only after
validation and executor stamping. Analysis invalidation, private graph switching
and retirement clear it. Task41 restores exact array/content identity and rebinds
the executor before synchronous UI readiness can observe the restored graph;
the final restore boundary remains. Actual compiled failure/recovery and D01
checks verify this path.

Reduced nonlinear matrix rows reuse their owned allocations; malformed or direct
alias targets retain the primitive copy fallback. Native uses `System.arraycopy`;
the script branch copies four ascending values per loop and then the exact tail.
Independent value/metadata/permuted-row/Crout oracles pass in native and compiled
contexts. This preserves arithmetic and does not establish deadline clearance.

The optional `GeneratedTemporalBehavior.GoalWorkUnits` contract supplies a
validated executable count for a profile, falling back to the existing maximum.
`Rb30Behavior` changes only RB56 FAULTED to nine units: eight existing startup
advances and one actual HIGH observation. Healthy, repair and customer retest
then retained 11/13 units (7/9 since 2026-12-28, with four startup advances); Q30 counts remain unchanged. Settlement, diagnostic proof
reservation and coordinator accounting use the same goal count. The RB56
dependency includes `faulted-profile-work-units=9`, separating old cache keys.
Trailing bookkeeping ends after the final real guarded step; existing finish,
stale-owner and publication checks remain. All electrical advances/observations
and five independent generated proof flows remain. Final count-only native147 passes the fixed RB56 temporal/electrical/guard pilot
and affected Q30/dependency/ownership suites. Compiled107 also passes fresh numerical/ownership/Task41 boundaries; no
admission or wall-time proof follows from the count correction.

The owned LU path keeps bounded baseline/current eligibility with its graph.
Distinct finite rows of size at most 128 and input magnitude at most 1e100 use
the proved finite trailing path; reciprocal/scaling guards and checked alias/
unsafe fallback remain. The helper gathers up to 8 immutable ascending upper
entries into scalars, unrolls 4 rows and handles exact 4/1–3 remainders inline.
It adds no calls, numeric buffer, cache or backend and preserves each cell's
multiply/subtract/store sequence. Lower scaling skips same-reference stores before
first underflow and preserves stable suffix compaction/null cleanup. Accumulated
stamps store before finite validation and can revoke eligibility; baseline
restoration and Task41 preserve proof flags. Historical source0A native132/
compiled87 Crout/failure-prefix/cleanup contracts and mapped emission checks keep
their original scope. These changes alone do not establish CPU speedup/admission.

The current script branch of the bounded trailing kernel accesses those already
owned primitive arrays directly, avoiding repeated GWT nested-array cast checks.
It gathers up to eight ascending nonzero upper entries into scalars and reuses
each lower row's factor across the group, with an exact1–7-entry final group.
Row independence permits that within-pivot order;
each cell retains ascending pivot arithmetic and its multiply/subtract/store.
The JVM kernel remains available to the same independent Crout oracle. Bound
eligibility, input scanning, reciprocal/scaling guards, unsafe/alias fallback and
workspace cleanup stay outside the script helper. Compiled A07 exercises the
actual script branch with the oracle and failure/ownership contracts; cohort
timing and admission remain separate evidence.

E06 may reuse its finite Newton initialization only after the owning executor
confirms the global accepted step at the exact time, with active state, duty,
timestep and all four port voltages unchanged. A model-local stepFinished
preparation cannot authorize reuse if a later model rejects the global step.
Accepted-boundary state follows existing solver context save/restore; reset and
restamp retire it. Electrical equations, residuals/current limiters and adaptive
rules retain their owners. Initialization can alter the numerical trajectory;
fixed-step electrical agreement alone does not imply adaptive-browser equivalence.

P07 reserves the first grid via landing clear of the owning courtyard, including
the existing margin, before other nets route across that outlet. Ordinary routing
keeps its zero-via-landing constructor. Layout16 and public epoch5 distinguish the
geometry interpretation; prior public epoch4 rejects before construction.

Only explicit private `tsjRb56Session=true` bench qualification selects360s HOLD;
default120s, end/timeout cleanup and normal admission rules remain unchanged.

The Q60 implementation remains UNQUALIFIED and normal RB56 publication is
disabled. `Rb56Plan` owns one immutable, versioned 40-60-package inventory,
terminal/net declarations, topology and independent named seed streams.
`Rb56Generator.Candidate` retains that exact plan, one
`RelayOutputGenerator.Assembly`, the adopted `Rb56PowerStageAssembly` and
`Rb56ControlTail.Result`; there is no parallel physical or diagnostic inventory.
`Rb56PhysicalAssembly` attaches owners to this existing graph.
`GeneratedBoardInstance` invokes the single `ServiceableBoardConstruction.complete`
boundary; it validates complete primary/ordered auxiliary backing and the actual
predeclared detachable leads against stationary board copper.

Typed capacitor/ESR, L/winding resistance, zener, optocoupler, fuse and opaque
converter specifications bind immutable recipes, catalog identities and actual
posts. L1 owns the ordinary 20 mH inductor and 0.5 ohm resistor as one package;
COUT retains its real series ESR; UAC owns all four hidden solver elements in
one seven-terminal package. Existing slot, inventory, acquisition, transaction
and rollback owners move or replace the complete backing. MAINAC controls both
actual input poles; domain-local power/storage observations retain separate
primary, secondary and external-load references. Instrument admission adds no
invented internal converter observations. Any board disconnect scans installed
detachment capabilities: typed L requires a current accepted owner/solver
observation and finite element/model currents both below 1 uA. The mutation
intent checks this before its permit; scoped atomic writes reuse that exact
authorization, while unscoped disconnects check before their first write.
Acquire/reconnect and existing charged-capacitor service semantics are unchanged.

Each channel's existing RPIN is a 100 kOhm SENSE-to-return bias. The shared
hysteretic variant uses 220 kOhm command-to-SENSE feedback, so the actual 1 Gohm
RSA fault releases a previously HIGH decision rather than latching near its
threshold. Both physical package identities remain unchanged; terminal/net/value
canonical data records the wiring and value correction. Native direct and
prior-HIGH hysteretic fault profiles pass their unchanged symptom oracles.

One fault declaration supplies four actual 1 Gohm resistor-value faults
(RENAC, REN, RSA, RDA) and the active single/second-channel relay coil-open fault.
Every candidate retains all five. The selected effect binds the exact original
physical resistor or relay, stays with that removed part, and does not infect a
healthy catalog replacement. Hypothesis replay constructs fresh graph owners
with the same full fault population and sealed admitted layout.

The existing `Rb30Behavior` owns a finite RB56 recipe: fresh LOW commands,
50 ms startup units, every two/four sensor combination, 30 ms settling,
and prior-input restoration for healthy/faulted/repair profiles. The faulted
profile takes eight startup units (0.4 s): a board with an open AC input still
reads 5 V on its 5 V rail at 200 ms. Healthy and repair profiles, including the
customer retest, take four (0.2 s): a cold good board is within 1% of its final
readings by 100 ms, and retest verdicts for wrong resistor values matched those
at 0.4 s (measured 2026-12-28). Its temporal
dependency records this recipe and its bounded adaptive CircuitJS
400 us maximum/50 ps minimum for RB56. E06's full24 matrix and independent
400/200 us assembled-graph sensitivity qualify the converter cadence; final
production temporal/model/restart checks and five-permutation GWT build pass.
Whole-family/player qualification remains pending; source-bound historical
50/100/200 us evidence retains its original scope. Q30 runs at a 20 us maximum,
qualified against a 2.5 us reference within 0.01 V + 1% by
`Q30SolverStepSensitivityContractTest`; 50 us failed that bound on a discharging
rail. It binds
current parts, external-load harnesses and the accepted final 10 ms windows.
Window means use actual step duration and 5 ms halves; 12 V mean/ripple/drift,
5 V extrema and actual load extrema decide function. Samples resolve current
slot/backing/endpoints and subscriptions close in finally. Live status is
provisional; it cannot substitute for the complete functional profile.

`Rb56PlayerFamilyCapability` registers RB56 as a disabled HARD candidate with
private qualification support. `RB56_BOARD_NORMAL@1` is a distinct immutable
physical token binding an accepted bounded P07 route, exact plan seeds,
declarations, geometry and the RB56 package/isolation contract; sharing the
router does not alias MEDIUM admission. `Rb56DiagnosticProvider` is the single
D01 provider over the complete five-member population, with domain-local DC
probes, exact hypothesis replay and existing guarded service preparation.
Declarations, fixed physical canaries and fault/service ownership tests do not
constitute the full production serial D01 proof or player qualification.
`Rb56QualificationVerifier`, behind the explicit developer route, is implemented to exercise
the same cold staged coordinator, full five-hypothesis production D01 receipt,
repair/retest and owner cleanup with the normal catalog held disabled. Its
historical200 us seed77 positive/forced browser attempts complete all five hypotheses
and six stages in59.334/60.015 s within unchanged90s/640/5s limits. Full receipt
hashing and application/host cleanup pass. Earlier50/100 us deadline and receipt
failures remain preserved. Those compiled results predate the complete-context
capacity and package escape corrections. The TO220/E04 component-face exits
now clear their own courtyards; their larger placement envelopes affect layout.
Medium placement now uses its degree-normalized objective weights when
choosing connected targets; the historical local-refinement overload is unchanged.
Historical source0A native132 passes11 affected suites, including fixed40/55/60 physical
canaries, Q30 temporal work, Task41/D01 restoration and original A07 LU contracts.
Build25 passes all5 GWT permutations; compiled87 passes306,503 pure/83 runtime
assertions,23 runtime cases,59 model assertions/21 rows and16 scale rows, with
actual Task41 injected failure/recovery and a scoped early-terminal canary.
Raw native133/134 retain all236 original400/200us comparisons and whole
raw/criteria/cleanup receipts exact129/130 and126/127 with zero exclusions.
This proves three fixed raw graphs, not a new full24 or player admission.

Historical source0A unprofiled normal55 compiled88 times out in HYPOTHESES at90398ms/520
work units:five replay installs, four completed repair/retest/restoration flows
and a partial fifth; cleanup passes and publication remains false. Historical source0A
normal Q30 seed10014 compiled89 passes85.7567492s observation/92.293s outer
under original90s/640/5s with exact replay `tsj-alpha/5/MEDIUM/RB30_CONTROL/10014`.
Frozen-plan40 packages/two channels and sampled443 units do not supply runtime
census or exact terminal work. Profile90 is closed CAPTURED/qualificationFAIL
at90029ms/448 work/max2316ms; original offline attribution and root closure/pin
audit pass. Its overlapping sample costs are not paired speed proof or an
independent profile90 review. All current bindings and cleanup pass. Historical
DE7/BFD, native131 panel rejection, full-six r7 FAIL2/6 and source85 visible40
r8 PASS307.383s/three checkpoints/four inspected images retain their own sources.
The earlier Reset correction preserves its synchronous current-owner handler
and settled-runtime guard. Native98's100-owner/96-inventory scope stays separate.
Source0A left exact60/two-channel visible/session and actual modest-machine
evidence outstanding. Courtyard grids remained unintegrated and not selected;
native135 source-neutral healthy55 census PASS32.677s retained exact121/131
raw/criteria/cleanup. Unit specialization was NO_GO from operation counts,
with source0A unchanged and no speed/admission claim.

The accepted-step E06 initialization and six strict private full D01 jobs remain
bound to the published solver source/build35. Invoked-input reuse audit3 matches
1,164 consumed physics/generation/D01 inputs, and reversing the audited combined
CirSim integration changes reproduces build35 bytes exactly. Whole source/WAR
inventories differ; the six jobs were not rerun, and current 100-owner/96-inventory
qualification is not claimed. Native physical-runtime reuse, compiled electrical
checks and model/fidelity limits retain their recorded scope.

`PcbWorkbenchController` exposes four resistor band names from existing canvas
render metadata without an original numeric-value row or plan/fault lookup.
`PlayerSession.adoptQualification` now starts a private TICKET from the actual
qualified retained owner, without inventing a normal launch request, profile or
replay. `privateQualification` hides and rejects new generation, replay and
save/load. Ordinary Shop/tray/physical repair and semantic session history retain
their existing owners. The explicit private modern route starts in the normal
north dock; native generation handlers refuse replacement while its modern
controller exists. Normal modern launch still uses the coordinator directly.

The bridge's availability checks the exact current controller, unreleased lease
and private session/generated-owner identity. End requires completed RESULTS.
The controller first revokes callbacks, increments its view token and cancels
the retest watchdog; JavaScript teardown accepts only the exact expected bridge,
releases its shell/modal/listener/observer/timer/native-panel owners, and leaves
a successor untouched. Java deletes only that exact global bridge and verifies
namespace absence. Only successful teardown permits session-token revocation and
owner release, before verifier graph/UI restoration; failed teardown retains the
owner for retry. Unmounted teardown also prevents late discovery initialization.

Current native162/build40 and normal167 presentation/lease canary pass. Modern26
passes ticket Accept, public diagnosis, ordinary four-band stock matching,
guarded replacement, repaired RESULTS and exact Close restoration. Its catalog
oracle intentionally follows the accepted unformed-lead policy: each of three
acquired parts exposes one enabled public RSA target; the first is selected.
Other guards and budgets remain. Classic22 passes one 317.862 s same-board
mixed/endurance window with three healthy checkpoints and real Reset/power/source
changes. Earlier failures and public visible15 retain their original epochs.
These scoped passes do not enable normal Q60 catalog/HARD or advanced durable
save/load. Q60 stays unaccepted pending admission/final qualification and actual
modest hardware, which is BLOCKED; historical Q30 risks remain. Neither resource
proxies nor these runs establish leak/FPS/p95 thresholds or causal speedup.
See [current private session evidence](task-evidence/Q60/private-session-mixed60-r1/README.md).

`PcbWorkbenchController` tracks the last detachment-readiness value used to
build its controls. The existing same-owner, settled `CirSim` update checks it
only while the workbench is actionable and actual supplies are disconnected.
A truth-value transition retires popup leases and refreshes the existing panels;
no timer, solver step, threshold or alternate readiness policy is introduced.
The frozen 40-part visible flow passes removal without reselection, ordinary
replacement with the original retained, powered customer retest and cleanup.
This does not qualify ordinary RB56 catalog or session flows.

Q60 must finish its bounded current-owner workbench, electrical/energy,
diagnostic/service and performance evidence. Public HARD requires fresh
Q60-based U05 calibration; REL-B owns advertised advanced normal-player and
save/load release proof. Typed model/digest/restart support retains U06's existing
transient restart semantics and separate fuse heat/blown-state provider; it does
not promise continuous energy replay or an RB56 U06 capture/load pass. Public
family/profile guards and the 90-second/640-unit/5-second budgets remain intact.

## Current U05/Q60 qualification chronology (2026-10-11)

The earlier implementation checkpoints describe Q60 as unqualified or
unaccepted. The finite admission recorded in [the current decision](task-evidence/Q60/reference-pc-admission-r1/README.md) supersedes those
statuses. Q60 is accepted within the finite reference-PC/model/corpus/session
scope; the modest-host requirement remains DEFERRED BY OWNER / NOT RUN. This
does not claim portability.

The private U05 feature path and six curated captures now pass native168,
actual GWT build41 and compiled168–171. Human findings remain NOT RUN and
HARD is not frozen. Dave's direct 2026-10-11 15:41 UTC all-clear superseded
the forwarded asynchronous answer misread as a new PC hold; no later direct
hold or new availability permission is pending. Current readiness and gates
ran under that authorization. Modest-host remains the only deferred requirement.

## Current REL-B private session identity and reconstruction

`PlayerSessionReplay` owns a separate epoch-bound held-RB56 private session
identity without a difficulty label. Normal identities remain validated by
`PlayerLaunchRequest`; public controller load/replay still rejects the private
namespace before generation. `PlayerSessionSave` accepts that internal identity
through its existing bounded codec while retaining public bytes/schema/model.
`PlayerSessionState.captureForQualification` requires exact current owner,
physical admission/controller, trusted historical cold receipt and explicit
debug/verifier scope. It supplies no fresh profile authority after mutation.

The explicit private coordinator restore checks scope and exact identity/request
before shared cancellation; existing staged publication replays/restores fields,
then compares the complete state signature. Abort restores the protected exact
owner/graph/history and power on failure. The original U06 verifier, with its
new guarded opt-in, proves one 44-part candidate's fresh reconstruction and corrupt
signature/physical realization rollback through real typed providers. Old lease
fixtures now assign and finally restore their exact current-controller field,
preserving the existing ownership guard and all former assertions.

Native170/GWT42/compiled175 pass within the [declared private-format scope](task-evidence/REL-B/private-session-roundtrip-r1/README.md).
Normal advanced durable load/menu/FileReader/population and human HARD remain
unqualified; no public catalog/profile/persistence enablement or transient
continuation follows. Existing 90s/640/5s caps and source/instrument owners remain.

## Current private advanced durable file transport

The existing RB56 retained transaction can opt into `tsjRb56Persistence=true`.
PlayerSessionController and the shared menu/Blob/FileReader controls then use
the accepted current private identity and restart codec only for that exact
qualified board. Default human/public catalog/profile/replay admission stays held.
The transaction is the sole manually scoped restore driver and owns expiry,
cancellation, failed-owner rollback, actual successor publication and exact
retirement. The controller retains its lease during private PREPARING without
exporting graph/proof/selected fault data; session tokens invalidate old controls.
Restored history becomes active again. Failed/cancelled file import can resume
preserved Results only from the exact live completed challenge and passed retest;
successful import invalidates completion and requires a new retest. Explicit
Return to board from an already displayed Results screen opens WORKBENCH while
retaining the actual passed result; it does not invoke failed-load recovery.
Native174/GWT44/headed184 qualify one source-guided saved relay service and two
actual powered customer retests, including completed failed/cancelled/retried
recovery. [Current scope and finite release gates](task-evidence/REL-B/saved-repair-retest-r1/README.md).
Native173/GWT43/headed181 pass for one44 source/Shop/file/recovery flow, as scoped
in [the current packet](task-evidence/REL-B/durable-file-flow-r1/README.md).
This is private software qualification, not public advanced release or human HARD.


## Current private recovery and text rendering boundary

The HTML entry now declares UTF-8; the existing production preview already serves
UTF-8 headers. Shop's generic isolation/readiness does not imply every provider's
stored-energy guard has passed. PlayerSessionController translates only the relay
provider's specific discharge refusal into actionable text and preserves every
other rejection and physical/catalog identity check. Existing provider guards and
source/replay ownership remain authoritative.

Native175/GWT45/headed186 qualify current normal UTF-8/held gates, real private44
early refusal and post-discharge acquisition, repaired-file retest, actual native
NotReadableError, one controlled late callback, and unchanged360000ms expiry during
PREPARING. Expiry cancels pending restoration before exact owner/bridge/session/
meter/coordinator retirement; it does not append a separate restore-cancel row.
[Evidence and finite release matrix](task-evidence/REL-B/release-matrix-r1/README.md).
Normal RB56 population and human HARD remain blocked/pending; no public enablement.


## Current compact private placement and screen annotations

Fresh held-RB56 requests carry immutable placement interpretation2. Legacy private
session1 replay selects1; private session2 replay names `rb56-placement-2`. Public
alpha5 and session/model1 framing remain. `GenerationRequest` binds version in
staged identity/plan cache; `Rb56Plan` and `Rb56Placement` carry it into constraints
and `GenerationDependencyContext`. Legacy canonical/dependency bytes omit the new
field. The optional versioned capability leaves other family API owners unchanged.
Private capture checks the actual owner's version. Restore derives the saved
request before coordinator/cache resolution and commits it only after successful
fresh publication and predecessor retirement; failure retains the active request.

V2 uses four compact attempts plus two established algorithm0/1 alternatives inside
the same six-placement/three-routing budget. The generator reserves one fallback
in the routed prefix, compacts accepted P07 strips, validates each changed axis and
selects the smallest legal outline with deterministic quality tie-breaks. The
compactor protects/copies via holes along the same monotone map as copper and
rigid package envelopes. V1 selection and P07 geometry remain byte exact. Route
quality, clearance, access, isolation, owner/electrical correspondence and90s/640/5s
limits are unchanged; this is bounded candidate selection, not optimal packing.

`PcbWorkbenchRenderer` collects exterior provider text through a scoped Graphics
collector restored in finally. It reserves the exact geometry returned by the
same installed-part drawing context, including lifted leads and face/occupancy,
plus pad bounds. `Graphics.MeasuredText` captures real Canvas metrics/style/CTM;
`PcbScreenLabelLayout` makes bounded view-space full-text placements with owner
leaders. One cache is keyed by projection/face/view/obstacles/text/metrics/style.
Provider annotations retain readable minima; no-slot provider labels retain
their full original text and an actionable zoom hint, while offscreen owners use
natural clipping. Physical reference/net/title `PcbSilkscreenLabel` markings now
follow a separate path in the same renderer: top-face text draws at its stored
projected baseline with the original logical font under fractional canvas scaling,
without a screen-size floor or view-space relocation. A scoped board clip keeps
ink on the PCB. Browser-measured glyph bearings/ascent/descent reserve conservative
board-clipped obstacles for provider placement in the same base canvas frame;
the existing provider CTM transforms those obstacles once. The drawing restores
both canvas state and Graphics' cached font/color state. No physical label metadata,
electrical graph, conductor target or saved geometry changes. Affine text/leader
coordinates remain explicit. [Physical silk projection scope](task-evidence/PCB/silkscreen-scale-r1/proposal.json).
The [earlier annotation evidence](task-evidence/PCB/compactness-r1/README.md)
records its own legacy/current interpretation boundary, via witness, fit/wheel
checks and real private1/private2 file reconstruction/retests; it does not certify
the newer physical-silk rendering path.


## Saved private placement 3 functional grouping and terminal banks

Saved private RB56 placement 3 is distinct from legacy1/compact2. The
versioned request, staged plan, constraints, dependency identity and private replay
bind it before cache lookup; capture checks the actual owner and restore commits
the saved request only after successful publication/retirement. Public alpha5,
session/model1 and epoch 16 remain. Electrical choices/values/faults/random seeds
continue through the existing plan; grouping reads its existing domain/region and
connectivity declarations. Two grouped, two established compact and two roomy
alternatives share the original six-placement/three-per-policy routing caps.

`PcbPlacementConstraints.requiresTwoLayerRouting` defaults false for existing
callers and is true for private RB56 placements 3 and 4. Its dependency field is conditional,
preserving saved 1/2 bytes. Required owners use the original three P07 candidates
even after a P05 success, and selection fails closed without a real accepted P07
winner. Actual RB56 admission remains unchanged and verifies the receipt/geometry.

The provider collector carries stable terminal-bank owner/order metadata.
`PcbScreenLabelLayout` tries complete ordered columns only for collinear owners,
using full ink metrics and existing obstacles/minimum font limits. Mixed-edge
parts and impossible banks retain individual full-text placement/fallback. The
view cache includes bank identity/order; projection remains presentation state,
without changing copper, probe/service targets or saved realization.
[Finite native/actual-input/file proof and held60 boundary](task-evidence/PCB/realism-r1/README.md).

## Accepted private placement 4 baseline and screen-bank inset

Fresh held RB56 requests use explicit placement 4; private sessions 4 name
`rb56-placement-4`. Saved 1/2/3 reconstruct their prior requests before cache
lookup, and retain their exact geometry. Public alpha5, session/model1 and
generation epoch 16 remain. Existing electrical plans, values, faults and random
concerns continue through their existing owners.

`PcbPlacementPlanner` reserves two tight ungrouped candidates, two retained
compact candidates with soft functional-group scoring, one moderate alternate
and the proven roomy algorithm 0 fallback. Tight candidates reuse the existing
protected-strip compactor before routing, preserving complete access envelopes
and isolation. `SeededPcbLayoutGenerator` routes one tight 0/1, one compact 2/3 and
roomy 5 within the same three candidates per policy; no new search is added.
Among legal routes, placement 4 compares 9 times area plus longest-side squared
before the prior deterministic tie-breaks. Saved 3 ordering/selection is unchanged.
Required P07 and actual RB56 physical admission remain fail-closed.

`PcbScreenLabelLayout` considers the same four full terminal-bank columns. It
prefers an already legal complete column whose ink lies inside an 8px projected
PCB inset, and otherwise keeps its original complete-text selection. Metrics,
fonts, source order, identities, obstacles and leader ownership remain. This
presentation preference changes neither physical geometry nor session identity;
the existing cache already includes the projected board rectangle.

[Finite evidence](task-evidence/PCB/density-v4-r1/README.md) records six native
P07 admissions, saved 3 literal geometry, eleven-input native 199 semantic reuse,
fresh label 273/GWT 56, four actual cold/render/input cases and real 3/4 files with
guarded repair/retest/Close. 44/42 visibly shrink; 60 is exact roomy fallback and
54 gains native area only. Current 53/54 cold/render and human/normal population
qualification remain unproved. Original candidate/evaluation/route/90s/640/5s
limits remain; this is bounded layout selection, not optimal packing.

## Accepted private5 density and tray-aware fit

Fresh held RB56 requests name private placement/session5 explicitly, retaining
saved1–4 interpretations and public alpha5/session-model1/epoch16. Existing
placement/layout owners select moderate4 for repeated declared control groups,
retain the tight prefix for single groups, and preserve compact/roomy alternatives
within six placements/three routes. Only private5 moderate demand uses factor2
over full protected package/access area. Existing full-text model-label scan
positions are stably partitioned to try content-near candidates first; all other
original candidates remain. No part/font/access/copper envelope is cut.

`PcbViewport` accepts a bench-fit bottom inset; the shared renderer initial/Fit
bench path reserves the24px collapsed or current expanded tray overlay. Its
actual viewport/hit bounds and world/session geometry remain unchanged. Existing
U01 numeric checks add height-limited closed/open expectations across both faces,
including the original no-drawer path. Final source is qualified by fresh U01,
actual GWT58 and actual60/54 initial/Fit bench plus saved4/5 repair flows.

[Finite evidence](task-evidence/PCB/density-v5-r1/README.md) separates reused
generation/session/labels, prior22053/60 cold/service, and final223/221 current
view/file input. All route/time/work limits remain. This is not optimal packing,
manufacturing clearance, human calibration or normal-population release. Both
component sides remain an assessed option requiring explicit lead/access mechanics.


## Current private6 single-group placement and saved5 identity

Fresh held RB56 requests and private sessions use placement6. Explicit LARGE5
constants/prefixes preserve saved5 before cache lookup/reconstruction, while
public alpha5/sessionmodel1/generationepoch16 remain. Existing1-4 branches are
unchanged. P07 remains required for3-6 and actual physical admission fails closed.

`PcbPlacementPlanner.planMedium` reuses the established3 group-centre target
and source-lane hints for6 tight candidates0/1. Existing whole-content/group
scoring and all protected envelopes remain. For one declared control group,
`SeededPcbLayoutGenerator` compares those two actual final route crops plus the
existingroomy5 fallback; repeated groups retain5's moderate/compact/roomy prefix.
No seed/count predicate, new weights, route algorithm or expanded search. All
six-placement/three-route and time/work/evaluation limits stay. Component poses
remain TOP; backside mechanics are assessed, not implemented.

[Finite final proof](task-evidence/PCB/density-v6-r1/README.md) records six current
and six exact saved5 native layouts, source-guided actual40/42/44 fit/zoom/body
input and real5/6 file restoration with guarded repair/retest/Close. Outline
reductions and conservative internal-empty-rectangle metrics are separate from
mixed locality/copper metrics and do not certify optimal/manufacturable packing.
View/label/fit owners stay byte-exact; final actual views are fresh. Human U05,
normal-population release and the additional30% target remain open.


## Measured remaining-domain packing boundary

Accepted private6 remains current. The original common80-unit primary/secondary
conductive-courtyard corridor, inward edgeport anchoring and full package/access
envelopes are preserved across both copper faces. Current53/60 have substantial
protected-free regions despite package/access occupancy36.62%/36.21% of their
sampled area. Full-axis compaction does not remove distributed2D pockets.

A completed-graph local reflow experiment retained the current legal poses,
existing score/rings and per-plan60000 evaluation limit, with full validation
and candidate5 unchanged. Native213 passed structural53/60 routing/admission,
but53 did not shrink
and60 gained only.24% area while copper/locality worsened. It was rejected;
no placement7 interpretation or implementation is shipped. Accepted6 raw owners
are restored byte-exact. [Actual assessment and limits](task-evidence/PCB/remaining-regions-r1/README.md).

Backside pose mirroring, face inspection/PTH access and side fingerprints exist.
RB56 side permission/planner geometry is still TOP/planar. A side-capable private
slice must preserve prior package dependency bytes and explicitly guard PTH
tails versus opposite bodies/probe/service access, with actual repair/save proof.
The current evidence favors demand-based primary/secondary macro packing first;
neither extra copper faces nor body faces remove the declared common corridor.


## Rejected domain packing and routed-category coverage

Accepted version 6 owners remain byte-exact. Domain-capacity hints on moderate candidate 4 passed
native 215 structural checks but grew the 60-part outline by 18.22%. Mixed-boundary-first
compact candidate 3 retained pure graph targets and existing candidates 2/4/5; native 217 lost the 53-part route.
Its lower preliminary score evicted successful candidate 2 from the compact category's
three-route selection, then new candidate 3 failed routing. No rejected version 7 implementation or
save interpretation ships. Existing placement score is not a routing witness;
further integration needs useful route coverage within the same cap. The common 80
isolation corridor remains; the 53-part board's lower primary-side vacancy is not itself a full
blanket reserve. Two-dimensional/backside possibilities remain unqualified.
[Actual trials, outcomes and retained limits](task-evidence/PCB/domain-packing-rejected-r1/README.md).

## Guarded private7 route selection and explicit saved6 replay (preceding checkpoint)

Fresh private RB56 requests select placement7; SINGLE_GROUP6 remains explicitly
named and parsed before plan-cache/proof lookup. Saved1-6/publicalpha5/sessionmodel1/
generationepoch16 retain their interpretation. Planner geometry and package/domain
constraints are unchanged; private7 changes the existing SeededPcbLayoutGenerator
route selection owner. Single groups keep0/1/5. Repeated groups preserve actual
moderate4/compact2/roomy5 order irrespective of preliminary rank. A validated
success in that same routing policy permits replacing only slot three with the
best remaining preliminary candidate. P05 success never counts as P07 success;
missing fallback placements do not enable that replacement. Full original ranks
remain recorded and route outcomes name the dynamic third request. Existing final
route crops/quality choose the winner under unchanged6/3/evaluation/resource caps.

This preserves the53-part candidate2 route and admits existing60-part tight1 with
12.42% less outline area. Five other current representative geometries and all
six saved6 literal layouts stay exact. Actual new60 Save/FileReader/Shop repair/
customer retest/cleanup and accepted6 file reconstruction/resave are independently
recorded. The latter unrepaired closure is raw FAIL/clean cleanup, not full-flow
PASS. No normal advanced release, optimal packing or new domain geometry is claimed.
See [finite current evidence](task-evidence/PCB/guarded-route-coverage-r1/README.md).

## Narrow private8 packing and explicit saved7 replay

Fresh private RB56 requests select placement8; GUARDED7 preserves the preceding
saved interpretation before cache/proof reconstruction. Publicalpha5, sessionmodel1
and generationepoch16 remain. PcbPlacementPlanner owns two additional narrow
shapes within the existing six candidates: algorithm0/group-centred placement at
aspect1.55 and package/access demand factors1.35 for3 and1.65 for repeated-group0.
The existing compactor validates complete envelopes, access and isolation.
Repeated candidate3 derives an advisory primary-band target from full demand
weighted by actual conductive courtyards. Mixed isolation packages seed their
common gap centre before ordinary components. Connected-target placement retains
soft group scoring while allowing the primary circuitry to use the available
vertical space. The existing common80 corridor and complete physical validators
remain authoritative; there is no new wall, seed/component table or fake connectivity.
Single-group0/1 and repeated-group4/2/roomy5 retain their geometry. The pure
repeated-control predicate is shared with the existing generator classification.

SeededPcbLayoutGenerator still owns policy-local route admission and selection.
Before a legal route, original fallback order stays. After moderate4 succeeds,
repeated groups may route tight3 second and roomier0 third; if0 failed placement,
the untried2 fills slot three. If4 fails,2 remains second and only its success
permits3 third. Single groups retain0/1 and may replace roomy5 with3 only after
their own policy succeeds. Missing retained chains cannot enable substitution,
P05 success cannot authorize P07, and route requests remain unique and bounded3.
Placement8 selects the least final area among already legal routes; preceding
versions preserve their former shape cost. Electrical graphs, packages, routing
rules, endpoint identities, margins, service/probe envelopes and budgets stay.

The six representative roots retain all parts/pads, with11.57%/3.37%/6.11%/24.57%/2.51%
less outline area on40/44/60/53/54;42 retains exact geometry. All saved7 and saved6
literal geometries stay exact. The53 copper route shortens and its largest
protected empty rectangle falls64.94% from the earlier narrow candidate shown
to the user. The independent fixture requires at least half the before rectangle
area; actual production captures distinguish this from a visual/packing optimum.
This finite result is not globally optimal packing,
normal advanced release or completion of the further30% target.
See [final inputs, gates, visible evidence and limitations](task-evidence/PCB/narrow-packing-r1/README.md).

## Connected private9 packing and explicit saved8 replay

Fresh private RB56 requests select placement9. Explicit NARROW8 dispatches before
cache/proof reconstruction, preserving published8 geometry and files. Publicalpha5,
sessionmodel1 and generationepoch16 remain. PcbPlacementPlanner changes only
single-control candidate0: square aspect1.0, measured package/access demand1.35,
connected electrical-neighbor centring with existing soft functional-group score.
Original single1/narrow3 and all repeated-control alternatives retain geometry;
SeededPcbLayoutGenerator's guarded policy-local routing/area selection stays exact.
No seed/component/fault predicates, new physical walls, graph, router or budgets.

42/root0 area falls6.86% and largest protected empty rectangle54.49%; copper
length grows6.46%. This is an explicit packing/locality tradeoff, not manufacturing
or optimality proof. Other five representative and untuned1/7 layouts remain exact8;
six literal saved6/7/8 cases protect replay. Actual42 guarded Shop resistor repair,
customer retest, Save/FileReader fresh-owner restore and cleanup PASS accompany
final native/GWT/input/image gates. Normal RB56/HARD and inherited performance
limits stay held. [Evidence and limits](task-evidence/PCB/connected-packing-r1/README.md).

## Pin-local private10 packing and explicit saved9 replay

Fresh private RB56 requests select placement10; explicit CONNECTED9 resolves
before cache/proof reconstruction. Public alpha5, session model1 and generation
epoch16 stay. PcbSupportPairPlacement owns advisory paired-net matching for
two-terminal capacitors, resistors, diodes and zeners. It requires two distinct
authoritative nets and compatible per-pad physical domains on an already placed
nonconnector with at least three pads. Same-region peers take precedence; distance
and canonical identities break ties. The target averages the two actual peer pin
positions after subtracting source-local pad offsets. This expresses a physical
relationship without assigning an inferred decoupling role or changing circuitry.

Only repeated-control candidate1 consumes that target and actual paired endpoint
span in the existing bounded placement search. It uses the established narrow
demand-sized shape and primary-band guidance; original0/3 and every single-control
path stay. SeededPcbLayoutGenerator may route it in the third slot only after that
same policy has tried and accepted narrow3 in the complete retained4/2/5 chain.
Otherwise the preceding guarded fallback stays. Full access, probe, isolation and
routing validators remain authoritative, with unchanged6/3/work/time caps.

On the six representatives,54/root42 area falls1.73%,23 paired endpoint spans
fall31.55% and copper length falls13.18%; the other five and untuned1/7 stay exact9.
Saved6/7/8/9 literal geometries remain independently checked. An initial single-
control holdout regression is retained and fixed by both repeated-control gates.
These finite fixtures do not prove all seeds, optimal packing, manufacturing
readiness or normal advanced release. [Evidence](task-evidence/PCB/pin-local-packing-r1/README.md).

## Vacancy-guided private11 packing

Fresh private RB56 requests select placement11; explicit PIN_LOCAL10 resolves
before cache/proof reconstruction. Public alpha5, session model1 and generation
epoch16 stay. PcbVacancyTargets owns a pure bounded coarse free-envelope search:
40-unit cells, conservative obstacles/partial cells, at most20000 cells and five
unique canonical center/corner origins. Checked arithmetic rejects invalid bounds.
PcbPlacementPlanner clips eligible single-domain parts against actual merged
per-terminal courtyards and established barrier axes; mixed isolation bodies keep
their existing boundary path. Complete package/access envelopes remain obstacles.

Only repeated-control candidate1 reuses five duplicate ring-zero evaluations for
those advisory targets. The first original evaluation and all existing fits,
physical access, global80 isolation, routing and search/work/time caps remain.
Typed-pair endpoint proximity retains weight3; unpaired parts prefer the pocket
center at0.25 distance weight, while complete envelope overlap earns area/40.
No seed, reference-designator or fault-specific placement is introduced.

The54/root42 representative shrinks1.10%, largest protected empty rectangle
31.17% and paired spans11.04%; copper length grows12.37%, an explicit tradeoff.
Other five representatives and four untuned roots retain exact10 geometry.
Ten literal10 before hashes plus full physical admission protect saved layouts.
Fault serviceability now follows the same supported fit/face inspection path as
diagnostic admission. Its production wrapper retains current controller/board
ownership; the renderer check additionally requires renderer ownership, actual
component/pad bindings and the exact simulation endpoint. Missing, covered,
misbound and stale targets still fail; camera/face state restores exactly. This
removes overview-pixel ambiguity from admission without inventing probe access.
Final native21/GWT five and real narrow54 plus saved10 restoration/customer retest/
closure pass. Finite evidence does not release population/performance gates.
[Accepted evidence and retained failures](task-evidence/PCB/pocket-packing-r1/README.md).

## Private12 role-specific physical copper widths

`PcbTraceWidthProfile` owns finite drawing-space profiles. Private interpretation12
selects `ROLE_TRACE@1`: HIGH_CURRENT13, SUPPLY/RETURN11, CONTROL/SIGNAL9. Placement
density remains11. Existing constructors and saved interpretations1–11 select
uniform9; their implicit-width canonical records remain unchanged. The private12
replay prefix and explicit profile canonical enter dependency identity before
cache/proof reconstruction. Publicalpha5/sessionmodel1/epoch16 are unchanged;
the qualified public single-face envelope rejects a nonlegacy profile.

`Rb56Placement` owns the interpretation-to-density and width-profile mapping.
Replay owner matching uses both fields along with family and exact seed: private12
uses density11 with role widths, while saved11 uses density11 with uniform widths.
Packing density alone cannot identify a saved owner. Capture and restoration keep
their current-owner, cold-proof, physical-admission and realization checks.

`PcbTraceGeometry` carries an immutable width through path normalization and
compaction. Layout validation requires the width declared for that net's role.
Routing, courtyard escapes, access reservations, clearance, crop and silkscreen
placement consume actual stroke geometry. Trace pairs retain their six-unit edge
gap; via clearance and actual foreign-pad closed contact remain separate rules.
The maximum pair clearance19 fits the existing10-unit routing grid/one-cell halo.

The conductor builder carries width into trace edges and exact probe surfaces.
`PcbCopperViewCache`, the workbench renderer and SVG backend consume those edges;
cuts/restores change current availability while preserving the original graph.
Physical and graph fingerprints distinguish nondefault widths. Valid generated
nets have one width; this does not promise arbitrary mixed-width taper unions.
Widths do not add ampacity, material resistance or manufacturing dimensions.
CircuitJS remains electrical truth with its existing ideal-copper model.

ROLE routing owns active failed-net promotion into the next existing P07 ordering
and nearest-to-reached branches on all three orderings. Current FULLER routing,
including uniform-width requests, uses the relaxed-plane turn lower bound; uniform
RESTRICTED retains its prior estimate. The helper reuses four directional arrays
plus an axial minimum and one construction scratch array. Both profiles use the
current reached-PTH endpoint contract. Candidate, branch, shared-expansion and host
budgets are unchanged. The current execution-boundary section above describes the
later bounded fixed-obstacle guidance and opt-in ordering stream.
Qualification and retained trial failures are tracked separately in the
[current evidence packet](task-evidence/PCB/role-widths-r1/README.md); implementation
ownership alone is not a normal advanced, performance or manufacturing release.

## Private13 connected vacancy preference

`PcbVacancyTargets.nearest` chooses an existing advisory origin by Manhattan
distance to the planner's weighted connected target. Arithmetic uses long deltas;
canonical order resolves ties and the returned point does not alias an input.
`PcbPlacementPlanner` applies this preference to density12 and later, repeated-control
candidate1, where the component has no paired support target. Pair-supported
components retain their existing pin-target preference. Target generation, five
origins, scoring weights, overlap reward, candidate/evaluation/routing allocation,
physical isolation and work/time limits keep their existing owners and bounds.

`Rb56Placement` maps private13 to density12 with ROLE_TRACE@1. Saved private12 maps
to density11 with the same width profile, and saved1–11 retain their prior rules.
`PlayerSessionReplay` distinguishes the private12 and private13 namespaces before
owner restoration. Public alpha5, session model1 and dependency epoch16 stay.
Qualification status and finite-seed limits are recorded in the
[nearest-vacancy evidence packet](task-evidence/PCB/nearest-vacancy-preference-r1/README.md).

## Developer occupancy diagnostics

Native-only `PcbOccupancyDiagnosticContractTest` exports accepted routed geometry
through existing package/access, conductive-domain, copper, via and silk owners.
Literal corridor fixtures check the diagnostic strip arithmetic against explicit
coordinates. The existing whitespace metric remains unchanged. The evidence
renderer retains every matching neighboring sampled obstacle and package axis
projection witnesses; its SVGs show both copper faces and their metric clearance
rectangles. Domain unions are descriptive bounding boxes, not allowed-placement
regions; sampled free space is not proof of package fit or routability. This
diagnostic contract and its artifacts are outside production player UI and do not
change generation or electrical behavior.

`PcbCanvasBoundaryContractTest` preserves the saved13 root4 negative fixture at
final routed-layout crop validation. Its native helpers verify full declared
component/terminal/net and power-input mappings and hash the live board graph
before/after generation. The separate full-plan hash includes placement metadata
and proves per-version purity. A passing negative fixture does not grant physical
admission or fix the crop; its evidence identifies the cause for a later versioned
guard. These helpers remain outside production player UI.


## Versioned final canvas containment

`PcbBoardLayout.ensureCanvasContainsBoard()` owns minimal virtual workbench
containment after routed content crop and disjoint tray placement. It requires a
mutable layout and computes checked right/bottom and both next dimensions before
publication. It never moves or resizes physical PCB/tray geometry. The existing
final footprint and geometry validators remain authoritative. The medium-board
generator invokes it for density13 and its density14 successor. It completes existing virtual-canvas
ownership; it does not change the physical planner area/extent/search limits.

Explicit saved14 maps to density13 with the same ROLE_TRACE/two-layer rules.
Explicit saved13 maps to density12, retains the exact private13 replay namespace,
and preserves the prior saved13 root4 rejection. Replay parsing/canonicalization
keeps13 and14 distinct before owner reconstruction; unknown versions reject.
Public alpha5, session model1 and dependency epoch16 remain unchanged. Independent
literal owner fixtures and full native source/live-graph comparisons live outside
the player UI. See the [canvas-owner evidence and limits](task-evidence/PCB/canvas-owner-fit-r1/README.md).

## Selected-board border reduction

Private current15 maps to density14. Its planner, routing requests and winner
selection retain version14 behavior. After selection, the generator reconstructs
the winner's final footprint positions and computes the access-envelope margin.
It may remove whole ten-unit steps of uniform excess border, preserving the
existing drawing-grid phase and board origin. The target starts at26 units and
includes each access-envelope protrusion plus10; this final policy can go below
the earlier conservative accessMargin+30 floor. Existing physical/access,
geometry, routing, clearance and two-layer validators remain authoritative.

The previous valid outline is the crop validator's fallback. A tighter candidate
uses `PcbBoardLayout.copyForCompaction()`, which shares immutable geometry values
while owning mutable collections and rectangles. Expected placement/route-quality
rejection retains the original selected layout; unexpected failures propagate.
Only a fully validated candidate replaces the winner and refreshes its actual
area/quality metadata. Canvas and disjoint parts-tray placement remain separate
from physical PCB dimensions. `copySealed()` retains its sealing contract through
the same private state-copy owner.

Replay parsing gives saved14 and current15 distinct canonical namespaces before
live reconstruction; public alpha5, session model1 and dependency epoch16 stay
unchanged. Direct source/terminal/pad/trace identities are stable. Derived
conductor serials are coordinate-sorted and can renumber between interpretations
when translation crosses a decimal digit boundary. Paired native proof therefore
requires complete translated junction/edge/provenance and land/terminal/probe
surface bijections, with literal negative fixtures, rather than raw serial equality.
See the [border-trim evidence and current gate status](task-evidence/PCB/post-selection-edge-trim-r1/README.md).

## Normal-player retained-route pocket refinement

All eleven active normal providers use `SeededPcbLayoutGenerator`. Immutable
`PcbPlacementConstraints.placementPackingVersion` explicitly selects packing4;
legacy/default1 and held private RB56 keep the original policy. The general
layout identity is20 and public replay is `tsj-alpha/7`; dependency canonicalization
includes nondefault packing interpretation. Historical private geometry-body
evidence records its explicit epoch normalization; current literal consumers
require layout20 and reject stale19. The player catalog remains eleven
enabled/twelve registered,
with HARD RB56 held from normal requests.

The original placement candidates, routing selection and fully finished winner
remain the incumbent. `RoutedCandidate` carries the exact plan returned after
`compactRouted` alongside its finalized layout through both small and medium
selection. This plan stays in the routing grid frame; the display crop may
translate by a non-grid amount and must never become a new router input.
The connected-pocket placement pass uses one canonical pass of at most five
existing vacancy origins per movable package, bounded by the existing60000 placement evaluations. Anchors,
isolation bodies, declared domains, access and source-grid phases remain intact.

`PcbPlacementPlanner.compactConnectedPairs` enumerates canonical disjoint pairs
joined by exact two-pad nets. Both packages must have two terminals, share the
same region/domain and linked-pad domain, and be movable without isolation bodies.
At least one other placed nonanchor component without an isolation body must
remain in their physical domain. This scope restriction preserves a proper
subgroup; the peer may belong to a different semantic region in that domain.
Each pair tries at most five existing vacancy origins as a common snapped
translation, retaining relative placement, geometry and identities. Both members
replace their source positions before fit and whole-plan validation. Area/wire
proxies must not grow and one must improve; the same60000 counter bounds the work.
`PcbPlacementCompactor.compactPairedVacancies` applies this pass and, only after a
placement change, the existing optional-budget strip compaction. Its only normal
caller is `beginPackingProbe`, after ordinary compaction and before same-placement/
headroom checks. Medium initial planning keeps the existing single-part behavior.
Obsolete packing3 is rejected; the current dependency identity includes4. The
unchanged `normal-packing@3` receipt identifies its shape rather than the search
interpretation.

One optional route uses the incumbent's P05 or resumable P07 strategy. Packing4
passes the already-measured incumbent via count as an immutable request-local
P07 cap. Ordinary routes keep their existing policy cap. Session and Search
carry the bound; both via-placement predicates enforce it, and publishing above
it is an invariant error. A cap may be reduced within0..policy.vias, with no
policy mutation, new candidate, cost/heuristic/order/RNG or budget change.
An unchanged placement does not route again. Primary medium six-placement/
three-per-strategy counters retain their meaning; all probe orderings, expansions and route time
contribute to aggregate work. Deterministic remaining expansion/order headroom
bounds the probe, without selecting geometry from elapsed clock time. Typed
physical/route-quality rejection keeps the immutable incumbent. Unknown failures,
cancellation and owner deadlines propagate.

`PcbPackingMetrics` owns bounded GRID10 final drawing occupancy, including package
access, both copper faces and widths, holes, labels and declared isolation. It
reconstructs footprints in authoritative package terminal order, including G/D/S.
The unchanged test sampler is an independent oracle. A fully validated alternative
wins only with strictly smaller area and no increase in Manhattan copper, vias or
the largest protected empty rectangle. Free cells are not proof of routability or
manufacturability. `PcbPackingProbeReceipt` binds actual work, route policy,
disposition and incumbent/selected geometry hashes. Layout and medium admission
retain that immutable generation history; it does not define electrical identity
or substitute for the live CircuitJS graph. The receipt also owns immutable
package-only metric evidence captured from the already-computed baseline and
candidate objects at the real packing decision. Explicit NOT_MEASURED,
BASELINE_UNAVAILABLE, BASELINE_ONLY, CANDIDATE_UNAVAILABLE and COMPARED states
distinguish skips, route rejection, unavailable grids and actual comparison.
Bounded reasons and state/disposition/strict-metric consistency are validated.
These diagnostic fields remain omitted from the normal-packing@3
canonical, graph/geometry/save/session identities, player UI and scoring.

**Gravity compaction (board realism, 2026-11-13).** `PcbPlacementConstraints.compactionVersion`
1 (`withGravityCompaction`) adds `PcbPlacementPlanner.compactGravity` to the
packing probe after paired-vacancy compaction. It slides each movable part toward
the board origin, X then Y, up to three rounds, stopping `GRAVITY_GAP` (20 units)
short of the nearest perpendicular-overlapping envelope. Every move must pass the
normal `fits` check and an escape check; the result must pass whole-plan `validate`
or the input plan is kept. The same version selects `PcbPackingMetrics.selects`
rule 1 instead of the strict rule: at least 5% less area, no extra vias, at most
25% more Manhattan copper, protected void ignored. The receipt's `MetricEvidence`
records the rule it was decided by. Opt-in: RB30 (`Rb30Plan`). RB56 is not opted
in: a short-lived placement 16 (connected-pocket packing plus gravity compaction)
raised board construction work enough that 6 of the 30 REL-B roots could no longer
fit the diagnostic proof inside the 640-unit job budget, so it was removed the same
day and `Rb56Placement.CURRENT_VERSION` is 15 again. One-face small boards are not
opted in: on one copper layer the compacted plans routed larger or not at all. The
dependency capture adds `placement.compaction`. `PcbBoardDensityContractTest`
reports courtyard fill per family and holds per-family floors.
Unsupported metric grids retain the NO_HEADROOM disposition with a distinct
diagnostic state; there is no repeated production measurement or routing loop.

The maintained medium-policy and Q30 corpus replay checks retain full raw
canonical observations while comparing every deterministic receipt field and
treating the single namespaced nonnegative packing wall clock as an observation.
Literal canaries preserve
work, route, hash and selection differences and reject malformed clocks; Q30
route rejections with no optional packing receipt compare entirely unchanged.
The actual verifier compiles all declared test definitions regardless selected
execution, so changing another test is a compiler-input change for native gates.

The initial packing2 informed44 comparison retained all admissions/source graphs,
with nine area gains and no protected metric regressions at its frozen candidate. Final15 native
contracts, the active11 matrix (220 admissions and exact replays), actual JDK8/GWT5
and headed normal repair/retest/download/FileReader flows pass. The subsequent
browser-test-only consumer migration is outside native/GWT/player inputs;
`check_publication.py` audits that single overlay against the immutable tested
seal and production provenance. It does not certify the unexecuted Edge wrapper.
Failures, finite-corpus limits and blocked profile-directory cleanup are recorded
in [normal packing r2](task-evidence/PCB/normal-packing-r2/RESULTS.md) and the task report.

Normal RC, Sensor, Relay, NPN, NMOS and composed Controlled Indicator now declare
their public physical title through existing `TroubleshootBoard` metadata at the
actual construction owner. Relay's RB15 branch retains its own title. Shared
silkscreen placement reserves at least the existing fallback title rectangle,
so shorter ink does not change cropping, other label positions or occupancy.
There is no draw-time label override. The paired44 proof retains exact numeric
geometry, graph, metrics and deterministic work; only the board-title text changes
in24 cases. Full geometry fingerprints intentionally reflect that text, while
font/bold equality is proved at unchanged source owners/call sites and inspected
in the actual player. Layout17/public6 remain; no physical algorithm changed.
See [title evidence and limits](task-evidence/PCB/normal-silkscreen-title-r1/README.md).

For controlled-indicator composition, `PhysicalConstructionMaterializer` assigns
public R/Q/LED references in canonical full-component-ID declaration order.
Connector markings remain declared. `BoardComponent` owns the one display name;
both initial mutable-resistor construction and generic supporting-resistor service
completion use it for their public service labels. Full logical, physical, slot,
part and repair identities remain the qualified IDs. The immutable reference
character reservation retains prior local-designator label widths in the live
seeded layout owner, while printed text uses the unique name. The generation
dependency key records this reservation at internal epoch17; the CircuitJS model
epoch remains6. The unused authored `ControlledIndicatorPcbLayoutFactory` is
unchanged and outside this delivery's qualified behavior. Its directly attempted
fixture exposed an existing connector pad-order failure before label placement;
both failed attempts remain in the [reference evidence](task-evidence/PCB/unique-public-references-r1/scope.md).

`Rb30Plan.part` assigns multi-rail public R/C/U/Q/D/LED/F/K references in its
existing deterministic declaration order. It counts prior category members, so
the result is independent of board HashMap traversal. Regulators and decision
chips share U; BJT and NMOS drivers share Q. Connectors keep their declared names.
The immutable `BoardComponent` name is also the resistor/relay service-label
authority; operational IDs and physical nameplates remain unchanged. Each label
retains its exact former ID-length reservation. Fresh paired44 proof retains
graph, physical geometry, label boxes/style/targets, routing and deterministic
work; only four RB30 cases' reference ink changes. The existing dependency key
already records names and reservation. No model/layout/save epoch changes.
The separate Rb56 plan is outside this naming change. See
[multi-rail reference evidence and limits](task-evidence/PCB/multirail-public-references-r1/README.md).

`NormalResistorReferences.create` is an explicit declaration policy for Sensor,
NMOS, NPN, normal Relay and RB15 resistors. It returns an immutable component
with the first unused positive R reference among the board's existing public
names. Membership checks do not depend on map traversal; callers retain sole
ownership of adding the result. There is no counter, RNG or post-layout rename.
Original IDs, type, package and ID-length label reservation remain authoritative,
including the existing constructor's capacity rejection. Generic component
defaults and predeclared Relay assembly manifests retain their original policy.
Primary resistor service captions use this same public name; generic supporting
service completion already does so. Operational component, capability, slot, pad
and probe identities remain separate from the printed mark. The existing
dependency fingerprint includes name and reservation; no epoch change is needed.
See [scope and validation boundary](task-evidence/PCB/legacy-resistor-references-r1/scope.md).

`ChipPinout` also owns the inert first-terminal reference rectangle for its four
supported packages. It derives this ink from declared terminal0's connected body
point and the package body; it has no live graph/fault input or commercial pin1
interpretation. `PhysicalPartRenderContext.getPackageDetailBounds` projects local
detail through the existing installed package pose or loose rigid pose, then the
same viewport as the body. `MultiTerminalRenderer` draws the dot only on supported
mounted/loose chips. The public pinout canvas uses the identical local rectangle
and names its first listed semantic terminal. Selection/probe/copper/geometry,
allowed package poses, layout17/public6 and menu event ownership remain unchanged.
Native literal/independent affine fixtures and actual normal mounted/removed U2
input qualify this render boundary; broader unchanged generation proof remains
its own frozen evidence. [Reference-mark evidence and limits](task-evidence/PCB/chip-reference-mark-r1/README.md).

`PhysicalPartRenderContext.getConnectedThroughHoleLand` exposes only an existing
modeled contact: exact current mounted slot/part, explicit component-pad binding,
individual connected lead, exposed PTH land and viewed mounting face. The normal
renderer adds a bounded `WorkbenchVisualTheme.contactCollar` inside that land
after provider paint. Empty/lifted/removed/loose/stale/non-PTH/covered/opposite-face
cases emit no collar. No solder material/quality/side state is inferred; no solver
current, continuity result or hidden fault is read for appearance. This convention
changes paint only. Existing land/drill, geometry, copper, probe/hit/identity and
all generation/mutation/save ownership stay intact. Three insertion-only source
boundaries, ordinary-solver lifecycle/token fixtures and actual normal Sensor/LED
measurement/repair/retest qualify the effect. [Contact evidence and limits](task-evidence/PCB/contact-collar-r1/README.md).

`PcbWorkbenchRenderer.emptyChipFootprint` derives inert assembly ink for the four
existing `ChipPinout` rectangular packages from an explicitly empty matching
physical slot with equivalent bound geometry realization. Top-mounted/top-view
only, it uses the immutable placed body and the existing pose/reference dot.
Inset/clip keep raster ink within that body; its existing envelope is reserved
among provider-label obstacles. Occupied/lifted parts retain ordinary provider
paint. No new geometry, graph/fault input, target, pin numbering, generation or
saved state is introduced. Native literal/transaction fixtures and actual normal
removal/face/reinstallation/repair views qualify this presentation boundary.
[Footprint evidence and limits](task-evidence/PCB/empty-chip-silk-r1/README.md).

`PcbWorkbenchRenderer.emptyResistorFootprint` separately handles an empty declared
axial resistor slot. It requires matching component/package and bound geometry
realization on the top silk face, and returns the placed body rather than a
courtyard or fallback span. The drawing path clips one inset, unfilled rounded
stroke to that projected body and reserves the same rectangle among existing
screen-label obstacles. It reads no bands, fault or electrical behavior and adds
no target, land or lead. Occupied slots, including lifted parts, retain ordinary
provider paint. The chip helper and its independent axial rejection remain
unchanged; axial fuse/diode packages and disallowed package poses gain no policy.
All three seeded resistor spans retain their existing geometry and identities.
See [axial guide scope and qualification boundary](task-evidence/PCB/empty-resistor-silk-r1/scope.md).

The shared installed/loose electrolytic provider passes the unchanged public
nameplate string to `WorkbenchVisualTheme.marking` within a centered can-face
band. Symmetric integer insets keep this band inside the existing metal disk;
the original complete-string fitter retains its minimum-font omission policy.
No package geometry, contact paint, target, graph, physical state or generation
input changes. Independent rectangle/ellipse fixtures and actual RC/multi-rail
inspection plus original-part removal/reinstallation qualify the paint boundary.
The wider first attempt was rejected by actual pad overpainting despite native
containment checks. [Evidence and limits](task-evidence/PCB/capacitor-face-marking-r1/README.md).

The shared ceramic painter also receives its existing render geometry. A pure
theme helper selects among seven fixed ink regions using the already painted
inner ellipse and both immutable terminal pad rectangles with one screen pixel
of clearance. It ranks valid regions by width, then height; the original full-
string fitter and contact draw order remain unchanged. This affects ink only,
including loose-part ink, without changing any package pose permissions or
electrical/physical identity. Literal and synthetic rectangle fixtures plus
actual RC/multi-rail installed/lifted/loose/original-restored views qualify the
boundary. [Evidence and limits](task-evidence/PCB/ceramic-face-marking-r1/README.md).


Implementation `91a5c31853f7a28a618a23d0c22a978ed4b51d55` (Validate non-admitting Source gate journal receipts)
normally pushed to origin/codex/q100-physical-feasibility; exact remote SHA verified.
Completion Gmail `1a1d02c01f52fb94` sent once. This documentation receipt sends no second email.
Final index10 PASS `9ec134b0593d82092626676488be782a79f512622bd54a4fa9579ddc7d350ccf`.


Implementation `19224b19e2ee66de8459e8a1d0c7e6e3d307bbfc` (Qualify direct Source process identity and cleanup)
normally pushed to origin/codex/q100-physical-feasibility; exact remote SHA verified.
Completion Gmail `1a1d0a4d6e799484` sent once. This documentation receipt sends no second email.
Final index15 PASS `ad50b4137510c95434f96c12af7b05de95d7543969987a55106abde15fe53319`.

## U12 DC current

`DcCurrentInstrumentMode` ("mA") measures through `SeriesMeterShunt`, a 1 ohm resistor
that is really in the live solver graph between the two probed posts, so the player
must open the circuit (lift a lead or cut a trace) and put the meter across the break.
The reading is the shunt's solved current, positive into the red probe. The graph audit
admits the shunt by its marker class. Its fuse opens above 200 mA, takes the shunt out
and stays open until the range is selected again; the bench supplies limit at 250 mA,
so a meter across a supply blows it. A customer retest removes the meter first, because
a 1 ohm path across an open part would stand in for that part. There is no burden
voltage choice, autoranging, AC current or ESR.

## E10 memory boards

`SequentialChipElm` is the shared CMOS base for `SrLatchElm` (431), `JkFlipFlopChipElm`
(432) and `ShiftRegisterChipElm` (433): 2 to 6 V, inputs with 0.3/0.7 thresholds,
push-pull outputs of 60 ohm, state changing only on accepted steps and lost with power.

`SequentialBoard` describes `ALARM_LATCH`, `SHIFT_LIGHT` and `JK_CONTROL` as inputs
through series resistors into one chip and lamps on its outputs.
`ScriptedLampFamilyState` judges them: it sets the switches open and the chip to its
power-up state, works a fixed list of actions, reads the lamps after each, and puts
both back. The session records only maintained switch positions, as for other boards;
a chip's memory restarts on load.

The candidate-fixture corpus test now routes each family's fixture board once and
offers that layout for its faults, as the player's own proof does.

## U10 logic probe

`LogicProbe` places one element in the solver graph from the red to the black probe: 1
megohm biased to half the board's highest marked DC supply. It is out of the graph on an
unpowered board, when another mode is selected and before a customer retest, and the
generated-board graph audit admits it beside the scope loads and the mA shunt. State
changes are read in `stepFinished`; only the two-second PULSE hold uses the wall clock.

## E13 AC switching

`ZeroCrossOptoTriacElm` and `TriacChipElm` are service chips, so their shop entry,
replacement and internal faults use the E12 owners. Their state follows the last accepted
step. The coupler overrides `getConnection` to keep its two sides apart. `AcLampGenerator`
declares a DC and an `E05AcInputModel` AC power input, and `AcLampFamilyState` sets a 50 us
step and judges the lamp by RMS current over three cycles. `AC_VOLTAGE` is a diagnostic
program step; the generation constraint instrument list does not include it.

## U11 bench signal generator

`BenchGenerator` owns the bench source: two clips, its settings and one `Source` element (a
600 ohm Norton source) that is in the live graph only while the output is on. It follows the
`ScopeInputLoads` pattern, so the graph audit admits it and every board teardown, board reset
and customer retest removes it. It stays on across meter and scope modes; while it drives,
`getActiveMeasurementReadiness` answers `SOURCE_ON`, so ohms, continuity and diode tests
refuse. More than 30 V across its terminals opens the output. The diagnostic program's
`GENERATOR_ON` and `GENERATOR_OFF` steps drive one fixed signal (100 Hz, 100 mV peak) and
release it on every exit. Generator use is not recorded in the session history or saved.

A family state may implement `GeneratedLiveTemporalSimulation` to have the live circuit run
forward each frame, and a running generator does the same. `SignalAmpGenerator` uses it so
its coupling capacitors charge and drain in seconds. An AC volts capture whose only change is
a non-repeating drift under 2 mV reads zero.

## MCU programmed controller

`ApplianceControllerElm` (dump type 436) is a service chip holding one fixed fan control
program; the [MCU-1 contract](task-evidence/MCU-1/README.md) states its electrical rules.
`ServiceChipSpecification.MCU_FAN` and `MCU_BLANK` share its DIP-8 package, so the shop,
replacement and internal faults use the E12 owners. The program keeps its state inside the
element and advances it with the solver's accepted step. `FanControllerFamilyState` sets a
0.2 ms step, implements `GeneratedLiveTemporalSimulation`, and saves and restores the
program's state around its four-condition functional check.

## Circuit import

`ImportedCircuit` reads CircuitJS export text itself and never loads it into the live
simulator. It accounts for every line and joins posts into nets by coordinate, wire and
ground symbol. `ImportedDesign` adds the author's declarations (which resistors are outside
loads, what each output does in each switch position) and names the design by a hash of the
source text and declarations. `ImportedAnalysis` solves the `ImportedBench` elements in a
private `CirSim`: the healthy circuit must match the declarations, and only a failure that
changes an output is a fault (a break, or a short inside a diode or capacitor). With a
capacitor, every switch position is emptied, switched on and read at 50 ms and 500 ms, so
"on after a moment" is a checkable behavior; a capacitor that would keep its charge with
the power off is refused. `ContactSwitchElm` and `ResistiveShortFaultEffect` give closed
switches and shorts a small resistance, since CircuitJS cannot solve a loop of bare wire. `ImportedFamilyCapability` registers
the design as the one family `IMPORTED_CIRCUIT` through the staged-family seam, so routing,
faults, diagnostic proof, repair and retest are the native owners;
`ImportedBoardGenerator` builds the board on `ServiceBoardKit`. No difficulty is promised
for an import. Its replay code alone cannot rebuild it, so it is never shown.

`ImportSupport` lists every element CircuitJS can write with what becomes of it; refusals are
named from it and `docs/IMPORT-SUPPORT.md` is generated from it by a contract. Anything the
board will not reproduce is refused (starting voltages, redefined stock models) or stated on
the check table (stock relay, chip package, LED color). `ImportedShare` is the portable file:
the circuit text, declarations, accepted replay and, for a saved game, the ordinary
`PlayerSessionSave`. Opening one reads, checks and builds from the text again through
`openCircuitFile`; a different reader version, missing text or altered contents are rejected.
The file names no fault. `tests/fixtures/import-corpus` is the qualification set.

CircuitJS draws NAND gates and comparators without supply pins and as ideal sources. An import
maps up to two of one kind onto one real package (74HC2G00 or LM393, `PoweredDualChipElm`)
fed from the board's source, with an unused half tied off. Because the drawing is more
forgiving than the part, `ImportedAnalysis` refuses an input that floats (a very weak test
pull moves it) or sits between levels, comparator inputs that are nearly equal or too close to
the supply, more than 20 mA from an output, an output that keeps switching, and behavior that
depends on the previous switch position. A fault that causes any of these is not admitted.
A chip board groups the parts that feed the chip so it routes on one face. The diagnostic
proof reads each net once, which keeps several switch positions inside the generation budget.

A CircuitJS single-pole relay becomes the stock `ServiceRelayElm` package (coil-open and
contact-open faults, `ReplaceableRelayCapability`, `MotorRelayReadiness`); its pickup and
contact figures are the stock part's, so behavior is checked with that part and not the drawn
one. A second source gets its own connector and power input, switched by the same board
power control. When it shares nothing with the first, its readings are taken against its own
return and a `MeasurementReferenceCapability` refuses a reading across the two. With push
buttons the declared states are a fixed sequence from switch-on (hold and release each in
turn, then the first again), so what a relay holds is part of the declaration; checking,
fault proof, scenarios and retest walk it in order after a power cycle. Without buttons,
behavior that depends on the previous switch position is still refused.

## Intermittent faults

X01 faults live in the element that fails, so they are solved by CircuitJS and travel with the
part. `CrackedResistorElm` (dump type 460) opens on a fixed cycle while voltage is on it.
`ServiceRelayElm.intermittent` selects a winding that goes high-resistance when warm or a
contact that misses alternate operations. All timing advances in `stepFinished` with the
solver's own step; `reset` clears it and it is never saved. `IntermittentFaultEffect` applies
the defect. `RelayOutputGenerator.generateIntermittent` builds the `INTERMITTENT_RELAY`
family on the relay output board, and `RelayOutputBehavior.intermittent` holds the longer
retest, which needs a 50 µs step to cover seconds of play.

## Part stress

X02 damage to LEDs, diodes, zeners, BJTs, MOSFETs, capacitors and relay coils is owned by
`PartStressMonitor`, held by each `PhysicalBoardRuntime`, so no generator registers it.
It reads the physical parts' backing elements after every accepted solver step of the
board's graph (not during meter stimulus, DC analysis or session restore) and accumulates
damage in simulation time. New failures are applied between solver operations, from
`observeSimulationTime`: shorts are stamped across the element's nodes in `stampCircuit`,
a burned LED or coil is a flag on its element. While any part is over its limit the live
loop advances extra board time. Damage is saved by part and element in the session's
optional `WEAR` section and is part of the state signature. A solver reset does not heal it.
Resistor and fuse damage keep their earlier owners.

## Part temperature

X03 surface temperature is derived state owned by `ThermalMonitor`, held by each
`PhysicalBoardRuntime`. It averages the power CircuitJS solves in each part's elements (and
any element its fault adds inside it), sampled every 31st accepted step, and moves a single thermal mass
toward `25 + kelvinPerWatt * power` over elapsed bench time (`CirSim.advanceThermalClock`),
the same way warming or cooling. It is not saved, never damages a part and never changes the
circuit. Players read it with the `TEMPERATURE` meter mode on the selected part. The
diagnostic program's `TEMPERATURE` step samples the settled value from the solved state, so a
board whose faults read alike in volts and ohms can still be proved solvable; only the
`WARM_RAIL` family declares it. Chips, connectors and transformers have no temperature.

## Return visits

X04 hand-back is owned by `ServiceInterval`. From the results screen the live board is settled,
sampled in ten pieces and the wear of each piece is stretched over its share of 40 hours,
through `PartStressMonitor` and the per-slot `ResistorStressDamageSystem`; failures happen in
the real graph. The job then reopens (`GeneratedChallengeController.reopen`) and runs its
ordinary customer retest. The outcome is one `HANDBACK` session-history operation, which also
supplies the return complaint; a reset ends the visit. A `CascadeFaultEffect` gives the
`TWIN_LAMP` family a casualty and its cause: the challenge fault is the open feed resistor,
and the leak that burned it stays on its own capacitor until that capacitor is replaced.

## Job review

X07 scoring is owned by `JobReview`, a read-only observer of the physical parts, the part
stress records and the session history. `PlayerSessionController` adds it to the snapshot
only on the results screen; nothing is stored, and no challenge state depends on it. A part
that owns the board's generated fault is never counted as a good part.

## Capacitance mode

X08 adds `CapacitanceInstrumentMode` (`CAP`), power off and discharged like the ohm ranges.
`CapacitanceMeasurementStimulus` is a 40 mV source behind 1 kohm, installed through the
ordinary `TemporaryMeasurementTransaction`. `CirSim.measureCapacitance` samples the solved
voltage across the probes for 400 steps and `CapacitanceReading.fit` solves the charge
balance for a capacitance and a parallel conductance. No part value is read. A path below
1 Mohm reads `PATH` or `SHORT` instead of a number, so a capacitor in circuit usually needs a
lead lifted. The range is 1 nF to 10 mF. 40 mV stays under the strictest discharge limit
(0.05 V on relay boards), so a test never locks the meter.

`CAPACITOR_INCORRECT_VALUE` shrinks the value of the physical part's own `CapacitorElm`. The
diagnostic program's `CAPACITANCE` step lifts the lead on its first pad, measures from the
lead to the second pad and reconnects it. Only `TIMED_LAMP` declares it: two parallel timing
capacitors, one through a 100 ohm series resistor so that CircuitJS has no ideal capacitor
loop. `SupportedEnvelope` admits two radial electrolytics since this board.
