/**
 * Copyright (C) 2009-2017 Simonsoft Nordic AB
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package se.simonsoft.cms.item.inspection;

import se.simonsoft.cms.item.CmsItemPath;
import se.simonsoft.cms.item.RepoRevision;
import se.simonsoft.cms.item.events.change.CmsChangeset;
import se.simonsoft.cms.item.events.change.CmsChangesetItem;

/**
 * 
 * #919 this service is now per-repository instead, avoiding the need for passing around inspection and allowing different impls per repository
 */
public interface CmsChangesetReader {

	/**
	 * @param revision The changeset to produce
	 * @return changeset at the revision, isOverwritten always set to false
	 */
	CmsChangeset read(RepoRevision revision);
	
	/**
	 * Useful when batch processing revisions to set a later revision, typically current HEAD,
	 * to compare to in order to provide {@link CmsChangesetItem#isOverwritten()} information.
	 * @param revision The changeset to produce
	 * @param referenceRevision Larger than or equal to revision, normally identical in subsequent calls in the same batch
	 * @return changeset at the revision, with isOverwritten set to true if referenceRevision contains a newer version of same item
	 */
	CmsChangeset read(RepoRevision revision, RepoRevision referenceRevision);

	/**
	 * Checks one item of a changeset against the current HEAD, without reading the changeset again.
	 * HEAD is looked up on each call, so the result is fresh also during long running indexing.
	 * Same result as {@link CmsChangesetItem#isOverwritten()} from {@link #read(RepoRevision, RepoRevision)}
	 * with HEAD as referenceRevision.
	 * <p>
	 * The item is overwritten if a later changeset, up to and including HEAD,
	 * has an item (explicit or derived) for the same path. Each item is considered in isolation:
	 * <ul>
	 * <li>File: changed, copied, replaced or deleted, also through a copy, move, replace or delete of an ancestor.</li>
	 * <li>Folder: deleted, replaced or moved, also through an ancestor, or its own properties differ at HEAD.
	 * Changes below the folder do not count. Implementations may compare properties only between revision and HEAD:
	 * properties that were changed and later changed back are then not detected, and the folder is reported current
	 * although it has the same properties as HEAD.</li>
	 * <li>Delete: the path exists again.</li>
	 * </ul>
	 *
	 * @param revision the changeset revision the item was read from, {@link CmsChangeset#getRevision()}
	 * @param item an item from the changeset at revision
	 * @return true if the item is overwritten at HEAD, false if it is current (always false when revision is HEAD)
	 * @throws IllegalArgumentException if revision is newer than HEAD
	 */
	boolean isOverwritten(RepoRevision revision, CmsChangesetItem item);

	/**
	 * 
	 * @param path a path to look at
	 * @param revision the peg revision to start looking at
	 * @return revision lower than or equal to peg revision, where the item was last touched (moved, edited), null if path does not exist at revision
	 */
	RepoRevision getChangedRevision(CmsItemPath path, long revision);
	
}
